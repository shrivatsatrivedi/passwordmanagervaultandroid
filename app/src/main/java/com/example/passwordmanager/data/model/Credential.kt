package com.example.passwordmanager.data.model

/** Decrypted, in-memory representation of a stored credential. */
data class Credential(
    val id: Long = 0,
    val title: String,
    val url: String = "",
    val username: String,
    val password: String,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
