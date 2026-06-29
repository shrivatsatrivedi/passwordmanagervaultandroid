package com.example.passwordmanager.data.repository

import com.example.passwordmanager.data.crypto.CryptoManager
import com.example.passwordmanager.data.db.CredentialDao
import com.example.passwordmanager.data.db.CredentialEntity
import com.example.passwordmanager.data.model.Credential
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth for credentials. Encryption/decryption happens here so
 * the rest of the app only ever sees plaintext [Credential]s and the database
 * only ever sees ciphertext.
 */
class CredentialRepository(
    private val dao: CredentialDao,
    private val crypto: CryptoManager
) {

    fun observeCredentials(): Flow<List<Credential>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): Credential? = dao.getById(id)?.toDomain()

    suspend fun save(credential: Credential): Long {
        val entity = credential.toEntity()
        return if (credential.id == 0L) {
            dao.insert(entity)
        } else {
            dao.update(entity)
            credential.id
        }
    }

    suspend fun delete(id: Long) = dao.deleteById(id)

    private fun CredentialEntity.toDomain() = Credential(
        id = id,
        title = title,
        url = url,
        username = crypto.decrypt(usernameEnc),
        password = crypto.decrypt(passwordEnc),
        notes = crypto.decrypt(notesEnc),
        updatedAt = updatedAt
    )

    private fun Credential.toEntity() = CredentialEntity(
        id = id,
        title = title.trim(),
        url = url.trim(),
        usernameEnc = crypto.encrypt(username),
        passwordEnc = crypto.encrypt(password),
        notesEnc = crypto.encrypt(notes),
        updatedAt = System.currentTimeMillis()
    )
}
