package com.example.passwordmanager

import com.example.passwordmanager.domain.PasswordGenerator
import com.example.passwordmanager.domain.PasswordOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class PasswordGeneratorTest {

    @Test
    fun generatesRequestedLength() {
        val pwd = PasswordGenerator.generate(PasswordOptions(length = 20))
        assertEquals(20, pwd.length)
    }

    @Test
    fun clampsLengthToBounds() {
        val tooShort = PasswordGenerator.generate(PasswordOptions(length = 1))
        val tooLong = PasswordGenerator.generate(PasswordOptions(length = 999))
        assertEquals(PasswordGenerator.MIN_LENGTH, tooShort.length)
        assertEquals(PasswordGenerator.MAX_LENGTH, tooLong.length)
    }

    @Test
    fun honoursOnlyDigitsOption() {
        val pwd = PasswordGenerator.generate(
            PasswordOptions(
                length = 16,
                useUppercase = false,
                useLowercase = false,
                useDigits = true,
                useSymbols = false
            )
        )
        assertTrue(pwd.all { it.isDigit() })
    }

    @Test
    fun guaranteesAtLeastOneFromEachSelectedSet() {
        val pwd = PasswordGenerator.generate(
            PasswordOptions(length = 12, useSymbols = true, useDigits = true)
        )
        assertTrue("expected a digit", pwd.any { it.isDigit() })
        assertTrue("expected a symbol", pwd.any { !it.isLetterOrDigit() })
        assertTrue("expected an uppercase", pwd.any { it.isUpperCase() })
        assertTrue("expected a lowercase", pwd.any { it.isLowerCase() })
    }

    @Test
    fun throwsWhenNoCharacterSetSelected() {
        assertThrows(IllegalArgumentException::class.java) {
            PasswordGenerator.generate(
                PasswordOptions(
                    useUppercase = false,
                    useLowercase = false,
                    useDigits = false,
                    useSymbols = false
                )
            )
        }
    }

    @Test
    fun successiveCallsDiffer() {
        val a = PasswordGenerator.generate(PasswordOptions(length = 24))
        val b = PasswordGenerator.generate(PasswordOptions(length = 24))
        assertTrue(a != b)
    }
}
