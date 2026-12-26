package com.guruprasad.mngexpense.ui.screens.account

import com.guruprasad.mngexpense.data.analytics.Analytics
import com.guruprasad.mngexpense.data.analytics.AppEvent
import com.guruprasad.mngexpense.data.analytics.Detail
import com.guruprasad.mngexpense.data.analytics.SignInMethod
import com.guruprasad.mngexpense.data.analytics.SignInStop
import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guruprasad.mngexpense.MngExpenseApp
import com.guruprasad.mngexpense.data.account.Account
import com.guruprasad.mngexpense.data.account.AccountError
import com.guruprasad.mngexpense.data.account.AccountPrefs
import com.guruprasad.mngexpense.data.account.AccountRepository
import com.guruprasad.mngexpense.data.account.AccountRules
import com.guruprasad.mngexpense.data.account.SignInCancelled
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** The sign-in form and the account page. Fields live here, so a password is never saved to disk. */
class AccountViewModel(private val app: MngExpenseApp) : ViewModel() {
    private val repository = app.accountRepository
    val account: StateFlow<Account?> = repository.account
    val googleAvailable = repository.googleAvailable

    /** "Sign in" as a screen of its own, before Home: once, and it can be skipped. */
    var showPrompt by mutableStateOf(!AccountPrefs.promptHandled(app) && account.value == null)
        private set

    var creating by mutableStateOf(true)
        private set
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<AccountError?>(null)
        private set

    /** The address a reset link was just sent to. */
    var resetSentTo by mutableStateOf<String?>(null)
        private set

    fun switchMode() {
        creating = !creating
        clearMessages()
    }

    fun clearMessages() {
        error = null
        resetSentTo = null
    }

    /** "Skip" on the screen before Home. It stays available in the menu. */
    fun skipPrompt() {
        AccountPrefs.setPromptHandled(app)
        showPrompt = false
        clearForm()
        Analytics.log(AppEvent.SIGN_IN_SKIPPED)
    }

    /** Opened from the tile, a shortcut or a notification: that screen now, the question next time. */
    fun postponePrompt() {
        showPrompt = false
    }

    fun submit() {
        val problem = if (creating) AccountRules.checkSignUp(name, email, password)
        else AccountRules.checkSignIn(email, password)
        run(problem, SignInMethod.EMAIL) {
            if (creating) repository.signUp(name, email, password) else repository.signIn(email, password)
            signedIn(SignInMethod.EMAIL, isNew = creating)
        }
    }

    fun google(activity: Activity) = run(signingInWith = SignInMethod.GOOGLE) {
        val isNew = repository.signInWithGoogle(activity)
        signedIn(SignInMethod.GOOGLE, isNew)
    }

    fun forgotPassword() = run(AccountRules.checkEmail(email)) {
        repository.sendPasswordReset(email)
        resetSentTo = email.trim()
        Analytics.log(AppEvent.PASSWORD_RESET_SENT)
    }

    fun signOut() = run {
        repository.signOut()
        Analytics.log(AppEvent.SIGNED_OUT)
    }

    fun delete(activity: Activity, password: String?) = run {
        repository.delete(activity, password)
        Analytics.log(AppEvent.ACCOUNT_DELETED)
    }

    private fun signedIn(method: SignInMethod, isNew: Boolean) {
        Analytics.log(if (isNew) AppEvent.SIGN_UP else AppEvent.LOGIN, Detail("method", method))
        AccountPrefs.setPromptHandled(app)
        showPrompt = false
        clearForm()
    }

    private fun clearForm() {
        name = ""
        email = ""
        password = ""
        clearMessages()
    }

    /** [signingInWith]: set when [action] signs in, to see in the reports how often that fails. */
    private fun run(
        problem: AccountError? = null,
        signingInWith: SignInMethod? = null,
        action: suspend () -> Unit
    ) {
        if (busy) return
        clearMessages()
        if (problem != null) {
            error = problem
            return
        }
        busy = true
        viewModelScope.launch {
            try {
                action()
            } catch (_: SignInCancelled) {
                // The user changed their mind, or Google refused the app: it reports both the same way
                signingInWith?.let { Analytics.log(AppEvent.SIGN_IN_FAILED, Detail("method", it), Detail("reason", SignInStop.CANCELLED)) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val reason = AccountRepository.errorOf(e)
                error = reason
                signingInWith?.let { Analytics.log(AppEvent.SIGN_IN_FAILED, Detail("method", it), Detail("reason", reason)) }
            } finally {
                busy = false
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { AccountViewModel(this[APPLICATION_KEY] as MngExpenseApp) }
        }
    }
}
