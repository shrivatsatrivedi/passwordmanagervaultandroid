package com.example.passwordmanager.core

import android.content.Context
import com.example.passwordmanager.data.crypto.CryptoManager
import com.example.passwordmanager.data.crypto.PinManager
import com.example.passwordmanager.data.db.AppDatabase
import com.example.passwordmanager.data.repository.CredentialRepository

/**
 * Tiny manual dependency-injection container. Keeps the app free of a DI
 * framework while still wiring every component in one place and sharing single
 * instances across the process.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val cryptoManager: CryptoManager by lazy { CryptoManager() }
    val pinManager: PinManager by lazy { PinManager(appContext) }
    val lockManager: AppLockManager by lazy { AppLockManager() }

    val credentialRepository: CredentialRepository by lazy {
        CredentialRepository(
            dao = AppDatabase.getInstance(appContext).credentialDao(),
            crypto = cryptoManager
        )
    }
}
