package com.guruprasad.mngexpense.data.account

import android.content.Context
import androidx.core.content.edit

/** Whether the "Sign in" screen was answered: signed in, or skipped. It is shown only once. */
object AccountPrefs {
    private const val FILE = "account_prefs"
    private const val KEY_PROMPT_HANDLED = "prompt_handled"
    private const val KEY_SAVED_RECORD = "saved_record"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun promptHandled(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_PROMPT_HANDLED, false)
    /** Which sign-in the user's database record was last saved for; empty when it isn't. */
    fun savedRecord(ctx: Context): String = prefs(ctx).getString(KEY_SAVED_RECORD, null).orEmpty()
    fun setSavedRecord(ctx: Context, value: String) = prefs(ctx).edit { putString(KEY_SAVED_RECORD, value) }

    fun setPromptHandled(ctx: Context) = prefs(ctx).edit { putBoolean(KEY_PROMPT_HANDLED, true) }
}

/** What can go wrong, in terms the user can act on. */
enum class AccountError {
    NAME_MISSING, EMAIL_INVALID, PASSWORD_MISSING, PASSWORD_SHORT,
    WRONG_LOGIN, OTHER_ACCOUNT, EMAIL_IN_USE, DISABLED, TOO_MANY_TRIES, OFFLINE, NO_GOOGLE_ACCOUNT, OTHER
}

object AccountRules {
    /** For new passwords only: someone with an older, shorter one can still sign in. */
    const val MIN_PASSWORD = 8

    private val EMAIL = Regex("[^\\s@]+@[^\\s@.]+(\\.[^\\s@.]+)+")

    fun checkEmail(email: String): AccountError? =
        if (EMAIL.matches(email.trim())) null else AccountError.EMAIL_INVALID

    fun checkSignIn(email: String, password: String): AccountError? =
        checkEmail(email) ?: AccountError.PASSWORD_MISSING.takeIf { password.isEmpty() }

    fun checkSignUp(name: String, email: String, password: String): AccountError? = when {
        name.isBlank() -> AccountError.NAME_MISSING
        else -> checkEmail(email) ?: AccountError.PASSWORD_SHORT.takeIf { password.length < MIN_PASSWORD }
    }
}
