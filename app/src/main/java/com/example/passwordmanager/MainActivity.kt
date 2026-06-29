package com.example.passwordmanager

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.passwordmanager.ui.appContainer
import com.example.passwordmanager.ui.edit.EditScreen
import com.example.passwordmanager.ui.lock.LockScreen
import com.example.passwordmanager.ui.theme.PasswordManagerTheme
import com.example.passwordmanager.ui.vault.VaultScreen

/**
 * Single-activity host. Extends [FragmentActivity] because [androidx.biometric.BiometricPrompt]
 * requires it. Sets FLAG_SECURE so the vault never appears in screenshots or the
 * app-switcher thumbnail.
 */
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()
        setContent {
            PasswordManagerTheme {
                AppRoot()
            }
        }
    }
}

/** In-app destinations after unlock. */
private sealed interface Destination {
    data object Vault : Destination
    data class Edit(val credentialId: Long) : Destination
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val lockManager = context.appContainer.lockManager
    val isUnlocked by lockManager.isUnlocked.collectAsStateWithLifecycle()

    var destination by remember { mutableStateOf<Destination>(Destination.Vault) }

    if (!isUnlocked) {
        // Reset to the vault root so we never resume into a half-filled edit form.
        destination = Destination.Vault
        LockScreen(modifier = Modifier.fillMaxSize())
        return
    }

    when (val dest = destination) {
        is Destination.Vault -> VaultScreen(
            onAdd = { destination = Destination.Edit(0) },
            onEdit = { id -> destination = Destination.Edit(id) },
            onLock = { lockManager.lock() },
            modifier = Modifier.fillMaxSize()
        )

        is Destination.Edit -> {
            BackHandler { destination = Destination.Vault }
            EditScreen(
                credentialId = dest.credentialId,
                onBack = { destination = Destination.Vault },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
