package com.metanoia.app.presentation.snackbar

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource

@Immutable
sealed interface SnackbarMessage {
    data class Text(val value: String) : SnackbarMessage
    data class Resource(val value: StringResource) : SnackbarMessage
}
