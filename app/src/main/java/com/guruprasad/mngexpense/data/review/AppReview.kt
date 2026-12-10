package com.guruprasad.mngexpense.data.review

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory
import com.google.android.gms.tasks.Task
import com.guruprasad.mngexpense.data.local.ExpenseDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Google Play in-app review: the "Rate this app" card that opens over the app, so the user can
 * rate without leaving it.
 *
 * Screens call [onHappyMoment] after something went well (an expense saved); [AppReviewHost]
 * listens, waits a moment and calls [maybeAsk], which asks only if [ReviewPolicy] agrees.
 */
class AppReview(
    private val context: Context,
    private val expenseDao: ExpenseDao,
    /** The rating card only works for apps installed from Google Play. */
    private val isFromPlay: () -> Boolean
) {
    private val _happyMoments = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val happyMoments: SharedFlow<Unit> = _happyMoments.asSharedFlow()

    /** When the app was first installed on this phone (kept across updates). */
    private val installedAt: Long by lazy {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime }
            .getOrNull() ?: System.currentTimeMillis()
    }

    /** Something went well: a good time to maybe ask for a rating. */
    fun onHappyMoment() {
        _happyMoments.tryEmit(Unit)
    }

    /** Shows Google Play's rating card if the time is right. Never throws. */
    suspend fun maybeAsk(activity: Activity) {
        try {
            if (!isFromPlay()) return
            val now = System.currentTimeMillis()
            val ask = ReviewPolicy.shouldAsk(
                daysWithExpenses = expenseDao.manualDaysCount(),
                installedAt = installedAt,
                lastAskedAt = ReviewPrefs.lastAskedAt(context),
                askCount = ReviewPrefs.askCount(context),
                now = now
            )
            if (!ask) return
            val manager = ReviewManagerFactory.create(activity)
            val info = manager.requestReviewFlow().await()
            // Play doesn't say whether the card appeared or what was chosen: count it as asked
            ReviewPrefs.recordAsked(context, now)
            if (activity.isFinishing || activity.isDestroyed) return
            manager.launchReviewFlow(activity, info).await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            // No Play Store, no network, quota: just don't ask this time
            Log.w(TAG, "In-app review not shown", e)
        }
    }

    /** Waits for a Play Services task (avoids the review-ktx add-on, which breaks R8). */
    private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
        addOnCompleteListener { task ->
            // Never call task.result unless it succeeded: on a cancelled task it throws, here on
            // the main thread, which would crash the app
            when {
                task.isSuccessful -> cont.resume(task.result)
                else -> cont.resumeWithException(
                    task.exception ?: IllegalStateException("Play review task cancelled")
                )
            }
        }
    }

    private companion object {
        const val TAG = "AppReview"
    }
}
