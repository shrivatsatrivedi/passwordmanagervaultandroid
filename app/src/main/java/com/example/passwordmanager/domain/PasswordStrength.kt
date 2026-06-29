package com.example.passwordmanager.domain

import kotlin.math.ln
import kotlin.math.roundToInt

enum class StrengthLevel(val label: String) {
    EMPTY(""),
    WEAK("Weak"),
    FAIR("Fair"),
    STRONG("Strong"),
    VERY_STRONG("Very strong")
}

data class StrengthResult(
    val level: StrengthLevel,
    /** Estimated entropy in bits. */
    val bits: Int,
    /** 0f..1f, suitable for a progress indicator. */
    val fraction: Float
)

/**
 * Estimates password strength from Shannon-style entropy: the size of the
 * character pool the password draws from, times its length. This is an
 * approximation (it doesn't penalise dictionary words), but it's transparent,
 * fast, dependency-free, and gives the UI a meaningful meter.
 */
object PasswordStrength {

    private const val STRONG_BITS = 100f // entropy at which the meter is "full"

    fun evaluate(password: String): StrengthResult {
        if (password.isEmpty()) return StrengthResult(StrengthLevel.EMPTY, 0, 0f)

        var pool = 0
        if (password.any { it.isLowerCase() }) pool += 26
        if (password.any { it.isUpperCase() }) pool += 26
        if (password.any { it.isDigit() }) pool += 10
        if (password.any { !it.isLetterOrDigit() }) pool += 32

        val bits = (password.length * (ln(pool.toDouble()) / ln(2.0))).roundToInt()
        val level = when {
            bits < 40 -> StrengthLevel.WEAK
            bits < 60 -> StrengthLevel.FAIR
            bits < 100 -> StrengthLevel.STRONG
            else -> StrengthLevel.VERY_STRONG
        }
        return StrengthResult(level, bits, (bits / STRONG_BITS).coerceIn(0f, 1f))
    }
}
