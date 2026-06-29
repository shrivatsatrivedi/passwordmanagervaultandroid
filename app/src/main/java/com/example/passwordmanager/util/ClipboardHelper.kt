package com.example.passwordmanager.util

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import androidx.core.content.getSystemService
import kotlinx.coroutines.delay

object ClipboardHelper {

    const val AUTO_CLEAR_MILLIS = 30_000L

    /**
     * Copies [value] to the clipboard, marking it sensitive so Android 13+ hides
     * it from the clipboard preview and excludes it from clipboard history.
     */
    fun copySensitive(context: Context, label: String, value: String) {
        val clipboard = context.getSystemService<ClipboardManager>() ?: return
        val clip = ClipData.newPlainText(label, value).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
        }
        clipboard.setPrimaryClip(clip)
    }

    /**
     * Suspends for [AUTO_CLEAR_MILLIS] then clears the clipboard — but only if it
     * still holds the value we copied, so we never wipe something the user
     * deliberately copied afterwards. Cancel the coroutine to abort early.
     */
    suspend fun clearAfterDelay(context: Context, copiedValue: String) {
        delay(AUTO_CLEAR_MILLIS)
        val clipboard = context.getSystemService<ClipboardManager>() ?: return
        val current = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
        if (current == copiedValue) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboard.clearPrimaryClip()
            } else {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }
}
