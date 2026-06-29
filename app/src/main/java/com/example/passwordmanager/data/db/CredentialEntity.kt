package com.example.passwordmanager.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Row as stored on disk. The sensitive fields ([usernameEnc], [passwordEnc],
 * [notesEnc]) hold AES-256-GCM ciphertext produced by
 * [com.example.passwordmanager.data.crypto.CryptoManager]; only [title] and [url]
 * are kept in plaintext so the list can be displayed and searched without
 * decrypting every row.
 */
@Entity(tableName = "credentials")
data class CredentialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val usernameEnc: String,
    val passwordEnc: String,
    val notesEnc: String,
    val updatedAt: Long
)
