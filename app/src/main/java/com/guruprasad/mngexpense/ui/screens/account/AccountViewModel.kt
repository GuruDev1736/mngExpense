package com.guruprasad.mngexpense.ui.screens.account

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
    }

    /** Opened from the tile, a shortcut or a notification: that screen now, the question next time. */
    fun postponePrompt() {
        showPrompt = false
    }

    fun submit() {
        val problem = if (creating) AccountRules.checkSignUp(name, email, password)
        else AccountRules.checkSignIn(email, password)
        run(problem) {
            if (creating) repository.signUp(name, email, password) else repository.signIn(email, password)
            signedIn()
        }
    }

    fun google(activity: Activity) = run {
        repository.signInWithGoogle(activity)
        signedIn()
    }

    fun forgotPassword() = run(AccountRules.checkEmail(email)) {
        repository.sendPasswordReset(email)
        resetSentTo = email.trim()
    }

    fun signOut() = run { repository.signOut() }

    fun delete(activity: Activity, password: String?) = run { repository.delete(activity, password) }

    private fun signedIn() {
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

    private fun run(problem: AccountError? = null, action: suspend () -> Unit) {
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
                // The user changed their mind
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                error = AccountRepository.errorOf(e)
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
