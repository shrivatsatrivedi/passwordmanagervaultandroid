package com.example.passwordmanager.domain

import java.security.SecureRandom

/** Options for [PasswordGenerator.generate]. */
data class PasswordOptions(
    val length: Int = 16,
    val useUppercase: Boolean = true,
    val useLowercase: Boolean = true,
    val useDigits: Boolean = true,
    val useSymbols: Boolean = true
)

/**
 * Generates cryptographically strong random passwords using [SecureRandom].
 *
 * Guarantees at least one character from every selected category (so a request
 * for symbols always yields a symbol), then fills the rest from the combined
 * pool and shuffles, keeping the result unbiased.
 */
object PasswordGenerator {

    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?/"

    const val MIN_LENGTH = 8
    const val MAX_LENGTH = 64

    private val random = SecureRandom()

    fun generate(options: PasswordOptions): String {
        val pools = buildList {
            if (options.useUppercase) add(UPPER)
            if (options.useLowercase) add(LOWER)
            if (options.useDigits) add(DIGITS)
            if (options.useSymbols) add(SYMBOLS)
        }
        require(pools.isNotEmpty()) { "At least one character set must be enabled" }
        val length = options.length.coerceIn(MIN_LENGTH, MAX_LENGTH)

        val chars = ArrayList<Char>(length)
        // Guarantee one character from each selected pool.
        pools.forEach { pool -> chars.add(pool[random.nextInt(pool.length)]) }

        val all = pools.joinToString("")
        while (chars.size < length) {
            chars.add(all[random.nextInt(all.length)])
        }

        // Fisher–Yates shuffle so the guaranteed characters aren't always first.
        for (i in chars.indices.reversed()) {
            val j = random.nextInt(i + 1)
            val tmp = chars[i]; chars[i] = chars[j]; chars[j] = tmp
        }
        return chars.joinToString("")
    }
}
