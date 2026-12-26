package com.guruprasad.mngexpense.ui.screens.onboarding

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import com.guruprasad.mngexpense.data.analytics.welcomeScreenName
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guruprasad.mngexpense.MngExpenseApp
import com.guruprasad.mngexpense.data.backup.BackupPrefs
import com.guruprasad.mngexpense.data.onboarding.OnboardingPolicy
import com.guruprasad.mngexpense.data.onboarding.OnboardingPrefs
import com.guruprasad.mngexpense.data.reminder.ReminderPrefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class OnboardingState {
    /** Looking up whether this is a new user (only until the first answer is saved). */
    CHECKING,
    SHOWING,

    /** Opened from the tile, a shortcut or a notification: that screen first, welcome next time. */
    POSTPONED,
    DONE
}

class OnboardingViewModel(private val app: MngExpenseApp) : ViewModel() {
    private val _state = MutableStateFlow(
        if (OnboardingPrefs.done(app)) OnboardingState.DONE else OnboardingState.CHECKING
    )
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    /** The app was asked to open a certain screen (see [OnboardingState.POSTPONED]). */
    private var postponed = false

    /** The page to open on: the one the user had reached. */
    val startPage: Int = OnboardingPrefs.page(app)

    init {
        if (_state.value == OnboardingState.CHECKING) viewModelScope.launch {
            val show = OnboardingPolicy.shouldShow(
                done = false,
                started = OnboardingPrefs.started(app),
                hasExpenses = try {
                    app.backupRepository.expenseCount() > 0
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Log.w("Onboarding", "Could not count expenses", e)
                    false
                },
                restoreAnswered = BackupPrefs.restorePromptHandled(app),
                askedNotifications = ReminderPrefs.askedPermission(app)
            )
            if (show) {
                OnboardingPrefs.setStarted(app)
                _state.value = if (postponed) OnboardingState.POSTPONED else OnboardingState.SHOWING
            } else {
                OnboardingPrefs.setDone(app)
                _state.value = OnboardingState.DONE
            }
        }
    }

    fun postpone() {
        postponed = true
        if (_state.value == OnboardingState.SHOWING) _state.value = OnboardingState.POSTPONED
    }

    /** Opened from the app icon again. */
    fun resume() {
        postponed = false
        if (_state.value == OnboardingState.POSTPONED) _state.value = OnboardingState.SHOWING
    }

    fun onPage(page: Int) {
        OnboardingPrefs.setPage(app, page)
        Analytics.screen(welcomeScreenName(page))
    }

    /** "Skip": keeps every default. */
    fun skip() {
        Analytics.log(AppEvent.WELCOME_SKIPPED)
        finish()
    }

    /** The last screen: saves the [budget] (null = none) and the reminder choice. */
    fun complete(budget: Double?, reminder: Boolean) {
        Analytics.log(AppEvent.WELCOME_FINISHED, Detail("budget", budget != null && budget > 0), Detail("reminder", reminder))
        ReminderPrefs.setEnabled(app, reminder)
        if (budget != null && budget > 0) app.appScope.launch {
            try {
                app.budgetRepository.setBudget(null, budget)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.e("Onboarding", "Saving the budget failed", e)
            }
        }
        finish()
    }

    /** A backup was restored: nothing left to set up. */
    fun restored() {
        // The notification question is still open: the app asks it next, as for any returning user
        OnboardingPrefs.setDone(app)
        _state.value = OnboardingState.DONE
    }

    private fun finish() {
        // Offered here: the first-launch question must not ask again
        ReminderPrefs.setAskedPermission(app)
        OnboardingPrefs.setDone(app)
        _state.value = OnboardingState.DONE
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { OnboardingViewModel(this[APPLICATION_KEY] as MngExpenseApp) }
        }
    }
}
