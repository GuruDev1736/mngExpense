package com.guruprasad.mngexpense.data.account

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class UserRecordsTest {
    private val asha = Account("Asha", "a@b.in", hasPassword = true)

    @Test
    fun `stores who the user is and how they sign in`() {
        assertEquals(
            mapOf("name" to "Asha", "email" to "a@b.in", "signInMethod" to "password", "createdAt" to 1L, "lastSignInAt" to 2L),
            UserRecords.fields(asha, createdAt = 1, lastSignInAt = 2)
        )
        assertEquals("google", UserRecords.fields(asha.copy(hasPassword = false), 1, 2)["signInMethod"])
    }

    @Test
    fun `a very long name is cut to what the database accepts`() {
        val name = UserRecords.fields(asha.copy(name = "x".repeat(500)), 1, 2)["name"] as String
        assertEquals(UserRecords.MAX_NAME, name.length)
    }

    @Test
    fun `the database rules know every field`() {
        val rules = File("../database.rules.json").readText()
        UserRecords.fields(asha, 1, 2).keys.forEach { assertEquals(it, true, "\"$it\": {" in rules) }
    }
}
