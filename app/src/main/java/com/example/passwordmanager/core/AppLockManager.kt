package com.example.passwordmanager.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Tracks whether the vault is currently unlocked. A single instance lives in the
 * [com.example.passwordmanager.core.AppContainer] and is flipped to locked by
 * [com.example.passwordmanager.PasswordManagerApp] whenever the process moves to
 * the background, so credentials are never visible after the app leaves the
 * foreground.
 */
class AppLockManager {
    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    fun unlock() { _isUnlocked.value = true }
    fun lock() { _isUnlocked.value = false }
}
