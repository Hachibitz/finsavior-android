package br.com.finsavior.ui.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordValidatorTest {

    @Test
    fun evaluate_acceptsStrongPassword() {
        val result = PasswordValidator.evaluate("FinSavior@2026")
        assertTrue(result.isValid)
        assertTrue(result.hasMinLength)
        assertTrue(result.hasUpperCase)
        assertTrue(result.hasLowerCase)
        assertTrue(result.hasNumber)
        assertTrue(result.hasSpecialChar)
    }

    @Test
    fun evaluate_rejectsMissingCriteria() {
        val short = PasswordValidator.evaluate("Ab1@")
        assertFalse(short.hasMinLength)
        assertFalse(short.isValid)

        val noSpecial = PasswordValidator.evaluate("FinSavior2026")
        assertFalse(noSpecial.hasSpecialChar)
        assertFalse(noSpecial.isValid)

        val noUpper = PasswordValidator.evaluate("finsavior@2026")
        assertFalse(noUpper.hasUpperCase)
        assertFalse(noUpper.isValid)

        val noNumber = PasswordValidator.evaluate("FinSavior@abc")
        assertFalse(noNumber.hasNumber)
        assertFalse(noNumber.isValid)
    }
}
