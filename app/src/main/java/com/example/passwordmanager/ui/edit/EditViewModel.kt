package com.example.passwordmanager.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.passwordmanager.core.AppContainer
import com.example.passwordmanager.data.model.Credential
import com.example.passwordmanager.data.repository.CredentialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val id: Long = 0,
    val title: String = "",
    val url: String = "",
    val username: String = "",
    val password: String = "",
    val notes: String = "",
    val error: String? = null,
    val loading: Boolean = false
) {
    val isEditing: Boolean get() = id != 0L
}

class EditViewModel(
    private val repository: CredentialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    /** Loads an existing credential for editing; pass 0 to start a new one. */
    fun load(id: Long) {
        if (id == 0L || _uiState.value.id == id) return
        _uiState.update { it.copy(loading = true) }
        viewModelScope.launch {
            repository.getById(id)?.let { c ->
                _uiState.value = EditUiState(
                    id = c.id, title = c.title, url = c.url,
                    username = c.username, password = c.password, notes = c.notes
                )
            } ?: _uiState.update { it.copy(loading = false) }
        }
    }

    fun onTitle(v: String) = _uiState.update { it.copy(title = v, error = null) }
    fun onUrl(v: String) = _uiState.update { it.copy(url = v) }
    fun onUsername(v: String) = _uiState.update { it.copy(username = v, error = null) }
    fun onPassword(v: String) = _uiState.update { it.copy(password = v, error = null) }
    fun onNotes(v: String) = _uiState.update { it.copy(notes = v) }

    /** Saves and invokes [onSaved] on success. */
    fun save(onSaved: () -> Unit) {
        val s = _uiState.value
        when {
            s.title.isBlank() -> { _uiState.update { it.copy(error = "Title is required") }; return }
            s.password.isBlank() -> { _uiState.update { it.copy(error = "Password is required") }; return }
        }
        viewModelScope.launch {
            repository.save(
                Credential(
                    id = s.id, title = s.title, url = s.url,
                    username = s.username, password = s.password, notes = s.notes
                )
            )
            onSaved()
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { EditViewModel(container.credentialRepository) }
        }
    }
}
