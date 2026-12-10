package com.guruprasad.mngexpense.data.update

import com.guruprasad.mngexpense.R
import android.app.Activity
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.tasks.Task
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Where a flexible update is. */
sealed interface UpdateState {
    data object Idle : UpdateState
    /** [percent] is null until Play knows the size. */
    data class Downloading(val percent: Int?) : UpdateState
    /** Ready: [AppUpdates.completeUpdate] restarts the app on the new version. */
    data object Downloaded : UpdateState
}

/** What a check found, for "Check for updates" in Settings. */
sealed interface CheckResult {
    data object UpToDate : CheckResult
    /** Play's update screen was shown. */
    data object Started : CheckResult
    /** A flexible update was declined recently: not asked again on launch (only by hand). */
    data object Skipped : CheckResult
    /** Installed some other way (e.g. a debug build): Play can't update it. */
    data object NotFromPlay : CheckResult
    data class Failed(val message: String) : CheckResult
}

/**
 * Google Play in-app updates (see [UpdatePolicy] for flexible vs immediate).
 *
 * Play shows its own update screens; they need an Activity result launcher, which the app's
 * main screen registers ([attach]). Only works for an app installed from Google Play.
 */
class AppUpdates(private val context: Context) {
    private val manager by lazy { AppUpdateManagerFactory.create(context) }

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    private var listening = false
    private var checkedOnLaunch = false
    /** The type of the Play screen last shown, to read its result. */
    private var shownType: Int? = null

    private val listener = InstallStateUpdatedListener { s ->
        _state.value = when (s.installStatus()) {
            InstallStatus.PENDING -> UpdateState.Downloading(null)
            InstallStatus.DOWNLOADING -> UpdateState.Downloading(
                s.totalBytesToDownload().takeIf { it > 0 }?.let { (s.bytesDownloaded() * 100 / it).toInt() }
            )
            InstallStatus.DOWNLOADED -> UpdateState.Downloaded
            else -> UpdateState.Idle // installed, canceled, failed
        }
    }

    /** The current version, e.g. "1.1". */
    val versionName: String by lazy {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
    }

    /** True when the Play Store installed the app (only then can it update it). */
    val isFromPlay: Boolean by lazy {
        val installer = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName)
            }
        }.getOrNull()
        installer == PLAY_STORE
    }

    fun attach(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        this.launcher = launcher
        if (!listening) {
            manager.registerListener(listener)
            listening = true
        }
    }

    fun detach(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        if (this.launcher == launcher) this.launcher = null
    }

    /** Once per app start: offer an available update. */
    suspend fun checkOnLaunch() {
        if (checkedOnLaunch) return
        checkedOnLaunch = true
        check(manual = false)
    }

    /**
     * On every return to the app: a flexible download may have finished while away, or an
     * immediate update was left half-way. Both must be picked up again.
     */
    suspend fun onResume() {
        if (!isFromPlay) return
        val info = runCatching { manager.appUpdateInfo.await() }.getOrNull() ?: return
        if (info.installStatus() == InstallStatus.DOWNLOADED) _state.value = UpdateState.Downloaded
        if (info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
        ) {
            show(info, AppUpdateType.IMMEDIATE)
        }
    }

    /** "Check for updates" in Settings, or the check at launch ([manual] false). */
    suspend fun check(manual: Boolean = true): CheckResult {
        if (!isFromPlay) return CheckResult.NotFromPlay
        if (_state.value == UpdateState.Downloaded) return CheckResult.Started // the "Restart" bar is showing
        val info = try {
            manager.appUpdateInfo.await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Couldn't check for updates", e)
            return CheckResult.Failed(e.message ?: e.javaClass.simpleName)
        }
        val action = UpdatePolicy.decide(
            available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE,
            flexibleAllowed = info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE),
            immediateAllowed = info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE),
            stalenessDays = info.clientVersionStalenessDays(),
            priority = info.updatePriority(),
            declinedAt = UpdatePrefs.declinedAt(context),
            now = System.currentTimeMillis(),
            manual = manual
        )
        return when {
            info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE -> CheckResult.UpToDate
            action == UpdateAction.NONE -> CheckResult.Skipped
            show(info, if (action == UpdateAction.IMMEDIATE) AppUpdateType.IMMEDIATE else AppUpdateType.FLEXIBLE) ->
                CheckResult.Started
            else -> CheckResult.Failed(context.getString(R.string.update_show_failed))
        }
    }

    private fun show(info: AppUpdateInfo, type: Int): Boolean {
        val launcher = launcher ?: return false
        shownType = type
        return runCatching {
            manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(type).build())
        }.getOrDefault(false)
    }

    /** The result of Play's update screen. */
    fun onFlowResult(resultCode: Int) {
        if (shownType == AppUpdateType.FLEXIBLE) {
            if (resultCode == Activity.RESULT_OK) UpdatePrefs.clearDeclined(context)
            else UpdatePrefs.setDeclined(context, System.currentTimeMillis()) // "No thanks"
        }
        shownType = null
    }

    /** Installs the downloaded flexible update; Play restarts the app. */
    fun completeUpdate() {
        manager.completeUpdate()
    }

    companion object {
        private const val TAG = "AppUpdates"
        private const val PLAY_STORE = "com.android.vending"
    }
}

/** Waits for a Play Services task without the extra coroutines library. */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}
