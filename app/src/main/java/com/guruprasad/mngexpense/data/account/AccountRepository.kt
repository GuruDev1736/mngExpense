package com.guruprasad.mngexpense.data.account

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** The signed-in user. [hasPassword] is false for someone who only uses Google. */
data class Account(val name: String, val email: String, val hasPassword: Boolean)

/** The user closed Google's account picker: not an error, nothing to show. */
class SignInCancelled : Exception()

/**
 * The optional account (Firebase Authentication, plus a record in [UserRecords]): name and
 * email only. Expenses never go through here; they stay on the phone, signed in or not.
 */
class AccountRepository(private val context: Context, private val scope: CoroutineScope) {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val records = UserRecords()
    private val credentials by lazy { CredentialManager.create(context) }

    private val _account by lazy { MutableStateFlow(auth.currentUser?.toAccount()) }
    val account: StateFlow<Account?> get() = _account.asStateFlow()

    /**
     * The "Web client" ID that the google-services plugin writes from google-services.json. Missing
     * until Google sign-in is set up in Firebase, hence the lookup by name (kept in res/raw/keep.xml).
     */
    @SuppressLint("DiscouragedApi")
    private val webClientId: String? =
        context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            .takeIf { it != 0 }?.let(context::getString)

    val googleAvailable: Boolean get() = webClientId != null

    init {
        // Saves the record if that didn't work out last time, e.g. the app was closed offline
        scope.launch { saveRecord() }
    }

    suspend fun signUp(name: String, email: String, password: String) {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await()?.user
        try {
            user?.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build())?.await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "The account was created, but not its name", e)
        }
        signedIn()
    }

    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        signedIn()
    }

    /** @return true for a new account, false when it already existed */
    suspend fun signInWithGoogle(activity: Activity): Boolean {
        val result = auth.signInWithCredential(googleCredential(activity)).await()
        signedIn()
        return result?.additionalUserInfo?.isNewUser ?: false
    }

    suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    suspend fun signOut() {
        auth.signOut()
        refresh()
        forgetGoogleChoice()
    }

    /**
     * Deletes the account for good. Firebase wants a recent sign-in, so the user confirms with
     * their [password], or with Google when it's null.
     */
    suspend fun delete(activity: Activity, password: String?) {
        val user = auth.currentUser ?: return refresh()
        val proof = if (password != null) EmailAuthProvider.getCredential(user.email.orEmpty(), password)
        else googleCredential(activity)
        user.reauthenticate(proof).await()
        // First the record: without the account, nobody may delete it any more
        AccountPrefs.setSavedRecord(context, "")
        records.delete(user.uid)
        user.delete().await()
        refresh()
        forgetGoogleChoice()
    }

    private suspend fun googleCredential(activity: Activity): AuthCredential {
        val option = GetSignInWithGoogleOption.Builder(checkNotNull(webClientId)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = try {
            credentials.getCredential(activity, request).credential
        } catch (_: GetCredentialCancellationException) {
            throw SignInCancelled()
        }
        check(result is CustomCredential && result.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            "Unexpected credential type"
        }
        return GoogleAuthProvider.getCredential(GoogleIdTokenCredential.createFrom(result.data).idToken, null)
    }

    /** So the next sign-in asks which Google account to use. */
    private suspend fun forgetGoogleChoice() {
        try {
            credentials.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Clearing the Google choice failed", e)
        }
    }

    private fun signedIn() {
        refresh()
        scope.launch { saveRecord() } // signing in doesn't wait for it, or fail with it
    }

    /** Once per sign-in, so it also keeps "last signed in" up to date. */
    private suspend fun saveRecord() {
        try {
            val user = auth.currentUser ?: return
            val createdAt = user.metadata?.creationTimestamp ?: 0
            val lastSignInAt = user.metadata?.lastSignInTimestamp ?: 0
            val key = "${user.uid}/$lastSignInAt"
            if (AccountPrefs.savedRecord(context) == key) return
            records.save(user.uid, UserRecords.fields(user.toAccount(), createdAt, lastSignInAt))
            AccountPrefs.setSavedRecord(context, key)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Saving the user record failed; trying again at the next start", e)
        }
    }

    private fun refresh() {
        _account.value = auth.currentUser?.toAccount()
    }

    private fun FirebaseUser.toAccount() = Account(
        name = displayName.orEmpty(),
        email = email.orEmpty(),
        // Right after signing up the list can still be empty: anyone without Google has a password
        hasPassword = providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID } ||
            providerData.none { it.providerId == GoogleAuthProvider.PROVIDER_ID }
    )

    companion object {
        private const val TAG = "Account"

        fun errorOf(e: Exception): AccountError = when (e) {
            is FirebaseNetworkException -> AccountError.OFFLINE
            is FirebaseTooManyRequestsException -> AccountError.TOO_MANY_TRIES
            is FirebaseAuthWeakPasswordException -> AccountError.PASSWORD_SHORT // before its parent, below
            is FirebaseAuthUserCollisionException -> AccountError.EMAIL_IN_USE
            is FirebaseAuthInvalidCredentialsException -> when (e.errorCode) {
                "ERROR_INVALID_EMAIL" -> AccountError.EMAIL_INVALID
                // Confirming a deletion with a different Google account
                "ERROR_USER_MISMATCH" -> AccountError.OTHER_ACCOUNT
                else -> AccountError.WRONG_LOGIN
            }
            is FirebaseAuthInvalidUserException ->
                if (e.errorCode == "ERROR_USER_DISABLED") AccountError.DISABLED else AccountError.WRONG_LOGIN
            is NoCredentialException -> AccountError.NO_GOOGLE_ACCOUNT
            else -> {
                Log.e(TAG, "Unexpected: ${(e as? FirebaseAuthException)?.errorCode}", e)
                AccountError.OTHER
            }
        }
    }
}

internal suspend fun <T> Task<T>.await(): T? = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        val error = task.exception
        when {
            error != null -> cont.resumeWithException(error)
            task.isCanceled -> cont.cancel()
            else -> cont.resume(task.result)
        }
    }
}
