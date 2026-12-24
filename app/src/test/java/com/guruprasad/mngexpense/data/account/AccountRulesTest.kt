package com.guruprasad.mngexpense.data.account

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountRulesTest {
    @Test
    fun `accepts real addresses, also with spaces around them`() {
        listOf("a@b.in", " asha.k+money@mail.example.co.in ").forEach { assertNull(it, AccountRules.checkEmail(it)) }
    }

    @Test
    fun `rejects what cannot be an address`() {
        listOf("", "asha", "asha@", "@b.in", "asha@mail", "a b@c.in", "a@b..in", "a@b.in.").forEach {
            assertEquals(it, AccountError.EMAIL_INVALID, AccountRules.checkEmail(it))
        }
    }

    @Test
    fun `a new account needs a name, an email and a long enough password`() {
        assertEquals(AccountError.NAME_MISSING, AccountRules.checkSignUp(" ", "a@b.in", "12345678"))
        assertEquals(AccountError.EMAIL_INVALID, AccountRules.checkSignUp("Asha", "a@b", "12345678"))
        assertEquals(AccountError.PASSWORD_SHORT, AccountRules.checkSignUp("Asha", "a@b.in", "1234567"))
        assertNull(AccountRules.checkSignUp("Asha", "a@b.in", "12345678"))
    }

    @Test
    fun `signing in accepts an older, shorter password`() {
        assertNull(AccountRules.checkSignIn("a@b.in", "123456"))
        assertEquals(AccountError.PASSWORD_MISSING, AccountRules.checkSignIn("a@b.in", ""))
    }
}
