package com.guruprasad.mngexpense.data.pay

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.guruprasad.mngexpense.R
import java.time.LocalDate

/** "Pay after adding": on/off and the chosen app. Off until the user turns it on. */
object PayPrefs {
    private const val FILE = "pay_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_PACKAGE = "package"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun enabled(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_ENABLED, false)
    fun setEnabled(ctx: Context, enabled: Boolean) = prefs(ctx).edit { putBoolean(KEY_ENABLED, enabled) }

    fun packageName(ctx: Context): String? = prefs(ctx).getString(KEY_PACKAGE, null)
    fun setPackageName(ctx: Context, name: String) = prefs(ctx).edit { putString(KEY_PACKAGE, name) }
}

object PayPolicy {
    /**
     * Paying makes sense for something being bought now: a new expense, dated today, in the home
     * currency. Not when correcting an expense or writing down yesterday's.
     */
    fun canPay(isEditing: Boolean, isForeign: Boolean, date: LocalDate, today: LocalDate): Boolean =
        !isEditing && !isForeign && date == today
}

data class PaymentApp(val packageName: String, val label: String)

/**
 * The UPI apps on this phone (Google Pay, PhonePe, Paytm, a bank's app, …): whatever can handle a
 * upi:// payment, so there is no list to keep up to date. See <queries> in the manifest.
 *
 * UPI has no standard link that opens an app's scanner without knowing whom to pay, so the app is
 * opened on its own first screen and the user taps Scan there.
 */
object PaymentApps {
    private const val TAG = "PaymentApps"

    fun installed(ctx: Context): List<PaymentApp> {
        val pm = ctx.packageManager
        return pm.queryIntentActivities(Intent(Intent.ACTION_VIEW, Uri.parse("upi://pay")), 0)
            .map { it.activityInfo.packageName }
            .distinct()
            .filter { pm.getLaunchIntentForPackage(it) != null }
            .mapNotNull { find(ctx, it) }
            .sortedBy { it.label.lowercase() }
    }

    /** The app, or null if it's not installed (any more). */
    fun find(ctx: Context, packageName: String): PaymentApp? = runCatching {
        val pm = ctx.packageManager
        PaymentApp(packageName, pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString())
    }.getOrNull()

    fun icon(ctx: Context, packageName: String): ImageBitmap? = runCatching {
        ctx.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap()
    }.getOrNull()

    /** The app to open after adding an expense; null when turned off or uninstalled. */
    fun active(ctx: Context): PaymentApp? =
        if (PayPrefs.enabled(ctx)) PayPrefs.packageName(ctx)?.let { find(ctx, it) } else null

    /** Opens [app], asking to unlock the phone first when MngExpense was opened over the lock screen. */
    fun open(activity: Activity, app: PaymentApp, message: String) {
        val keyguard = activity.getSystemService(KeyguardManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && keyguard.isKeyguardLocked) {
            keyguard.requestDismissKeyguard(activity, object : KeyguardManager.KeyguardDismissCallback() {
                override fun onDismissSucceeded() = launch(activity, app, message)
            })
        } else launch(activity, app, message)
    }

    private fun launch(activity: Activity, app: PaymentApp, message: String) {
        val text = try {
            activity.startActivity(checkNotNull(activity.packageManager.getLaunchIntentForPackage(app.packageName)))
            Analytics.log(AppEvent.PAY_APP_OPENED)
            message
        } catch (e: Exception) {
            // Uninstalled or disabled meanwhile; the expense itself is saved
            Log.w(TAG, "Couldn't open the payment app", e)
            activity.getString(R.string.pay_open_failed, app.label)
        }
        Toast.makeText(activity.applicationContext, text, Toast.LENGTH_LONG).show()
    }
}
