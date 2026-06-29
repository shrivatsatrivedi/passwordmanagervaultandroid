package com.example.passwordmanager.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.passwordmanager.core.AppContainer
import com.example.passwordmanager.core.AppLockManager
import com.example.passwordmanager.data.crypto.PinManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LockUiState(
    val isSetupMode: Boolean = false,
    val error: String? = null
)

class LockViewModel(
    private val pinManager: PinManager,
    private val lockManager: AppLockManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LockUiState(isSetupMode = !pinManager.isPinSet()))
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    val biometricEnabled: Boolean get() = pinManager.biometricEnabled

    /** Create the PIN on first launch. Returns true on success. */
    fun createPin(pin: String, confirm: String, enableBiometric: Boolean): Boolean {
        when {
            pin.length < MIN_PIN_LENGTH ->
                return fail("PIN must be at least $MIN_PIN_LENGTH digits")
            pin != confirm ->
                return fail("PINs don't match")
        }
        pinManager.setPin(pin)
        pinManager.biometricEnabled = enableBiometric
        unlock()
        return true
    }

    /** Validate the PIN on subsequent launches. Returns true on success. */
    fun submitPin(pin: String): Boolean {
        if (!pinManager.verifyPin(pin)) return fail("Incorrect PIN")
        unlock()
        return true
    }

    /** Called after a successful biometric prompt. */
    fun onBiometricSuccess() = unlock()

    fun clearError() = _uiState.update { it.copy(error = null) }

    private fun unlock() {
        _uiState.update { it.copy(error = null) }
        lockManager.unlock()
    }

    private fun fail(message: String): Boolean {
        _uiState.update { it.copy(error = message) }
        return false
    }

    companion object {
        const val MIN_PIN_LENGTH = 4

        fun factory(container: AppContainer) = viewModelFactory {
            initializer { LockViewModel(container.pinManager, container.lockManager) }
        }
    }
}
