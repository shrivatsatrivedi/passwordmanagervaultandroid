package com.example.passwordmanager.ui

import android.content.Context
import android.content.ContextWrapper
import androidx.fragment.app.FragmentActivity
import com.example.passwordmanager.PasswordManagerApp
import com.example.passwordmanager.core.AppContainer

/** Retrieves the process-wide [AppContainer] from any [Context]. */
val Context.appContainer: AppContainer
    get() = (applicationContext as PasswordManagerApp).container

/** Unwraps the [FragmentActivity] that a Compose [Context] is hosted in. */
fun Context.findActivity(): FragmentActivity {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    error("No FragmentActivity found in context chain")
}
