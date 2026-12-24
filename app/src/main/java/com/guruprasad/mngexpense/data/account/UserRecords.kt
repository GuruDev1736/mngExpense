package com.guruprasad.mngexpense.data.account

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.withTimeoutOrNull

/**
 * One record per signed-in user in Firebase Realtime Database, at users/<user ID>: who uses the
 * app, never what they spend. The fields must match database.rules.json, which lets each user
 * reach only their own record.
 */
class UserRecords {
    private val database by lazy { FirebaseDatabase.getInstance(URL) }

    private fun record(uid: String): DatabaseReference = database.getReference("users").child(uid)

    /** Offline, this waits until the phone is online again. */
    suspend fun save(uid: String, fields: Map<String, Any>) {
        record(uid).setValue(fields).await()
    }

    suspend fun delete(uid: String) {
        // The database would wait for a connection forever; here the user is waiting for an answer
        withTimeoutOrNull(DELETE_TIMEOUT_MS) {
            record(uid).removeValue().await()
            true
        } ?: throw FirebaseNetworkException("Deleting the user record timed out")
    }

    companion object {
        private const val URL = "https://mngexpense-4b711-default-rtdb.asia-southeast1.firebasedatabase.app"
        private const val DELETE_TIMEOUT_MS = 15_000L
        const val MAX_NAME = 100

        fun fields(account: Account, createdAt: Long, lastSignInAt: Long): Map<String, Any> = mapOf(
            "name" to account.name.trim().take(MAX_NAME),
            "email" to account.email,
            "signInMethod" to if (account.hasPassword) "password" else "google",
            "createdAt" to createdAt,
            "lastSignInAt" to lastSignInAt
        )
    }
}
