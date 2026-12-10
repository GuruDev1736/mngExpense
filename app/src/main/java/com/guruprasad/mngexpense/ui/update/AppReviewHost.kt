package com.guruprasad.mngexpense.ui.update

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.guruprasad.mngexpense.MngExpenseApp
import kotlinx.coroutines.delay

/**
 * Put once at the top of the app. After a happy moment (an expense saved), waits until the
 * user is back on the previous screen, then maybe shows Google Play's rating card.
 */
@Composable
fun AppReviewHost() {
    val review = (LocalContext.current.applicationContext as MngExpenseApp).appReview
    val activity = LocalActivity.current ?: return
    LaunchedEffect(review, activity) {
        review.happyMoments.collect {
            delay(SETTLE_MS) // let the edit screen close first
            review.maybeAsk(activity)
        }
    }
}

private const val SETTLE_MS = 1_200L
