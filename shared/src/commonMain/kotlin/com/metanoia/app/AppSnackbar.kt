package com.metanoia.app

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.staticCompositionLocalOf
import com.metanoia.app.presentation.snackbar.SnackbarMessage
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

val LocalAppSnackbar = staticCompositionLocalOf<AppSnackbar?> { null }

class AppSnackbar {
    internal val hostState = SnackbarHostState()

    suspend fun showSnackbar(message: String) {
        if (hostState.currentSnackbarData?.visuals?.message != message) {
            hostState.showSnackbar(message)
        }
    }

    suspend fun showSnackbar(message: StringResource) {
        showSnackbar(getString(message))
    }

    suspend fun showSnackbar(message: SnackbarMessage) {
        when (message) {
            is SnackbarMessage.Text -> showSnackbar(message.value)
            is SnackbarMessage.Resource -> showSnackbar(message.value)
        }
    }
}
