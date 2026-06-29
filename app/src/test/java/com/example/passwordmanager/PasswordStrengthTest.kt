package com.example.passwordmanager

import com.example.passwordmanager.domain.PasswordStrength
import com.example.passwordmanager.domain.StrengthLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordStrengthTest {

    @Test
    fun emptyPasswordIsEmptyLevel() {
        val result = PasswordStrength.evaluate("")
        assertEquals(StrengthLevel.EMPTY, result.level)
        assertEquals(0f, result.fraction, 0.0001f)
    }

    @Test
    fun shortSimplePasswordIsWeak() {
        assertEquals(StrengthLevel.WEAK, PasswordStrength.evaluate("abc").level)
    }

    @Test
    fun longMixedPasswordIsStrongOrBetter() {
        val strong = PasswordStrength.evaluate("Tr0ub4dour&3xplosionLongPhrase!")
        assertTrue(strong.level >= StrengthLevel.STRONG)
    }

    @Test
    fun fractionIsClamped() {
        val result = PasswordStrength.evaluate("a".repeat(200))
        assertTrue(result.fraction in 0f..1f)
    }

    @Test
    fun moreCharacterVarietyIncreasesEntropy() {
        val lettersOnly = PasswordStrength.evaluate("abcdefghij")
        val mixed = PasswordStrength.evaluate("aB3!efghij")
        assertTrue(mixed.bits > lettersOnly.bits)
    }
}
