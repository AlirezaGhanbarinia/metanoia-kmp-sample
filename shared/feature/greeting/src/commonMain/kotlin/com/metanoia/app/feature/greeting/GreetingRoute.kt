package com.metanoia.app.feature.greeting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.metanoia.app.feature.resources.Res
import com.metanoia.app.feature.resources.compose_multiplatform
import com.metanoia.app.feature.resources.enable_notifications
import com.metanoia.app.feature.resources.notifications_enabled
import com.metanoia.app.feature.resources.notifications_not_enabled
import com.metanoia.app.feature.resources.send_test_notification
import com.metanoia.app.feature.resources.show_dynamic_test_snackbar
import com.metanoia.app.feature.resources.show_test_snackbar
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun GreetingRoute(state: GreetingUiState, onAction: (GreetingAction) -> Unit) {
    GreetingScreen(state = state, onAction = onAction)
}

@Composable
private fun GreetingScreen(state: GreetingUiState, onAction: (GreetingAction) -> Unit) {
    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer).safeContentPadding().fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(onClick = { onAction(GreetingAction.Toggle) }) {
            Text("Click me!")
        }
        if (state.notificationPermission != NotificationPermissionState.Unavailable) {
            Button(
                enabled = state.notificationPermission != NotificationPermissionState.Requesting,
                onClick = { onAction(GreetingAction.EnableNotifications) },
            ) {
                Text(stringResource(Res.string.enable_notifications))
            }
            when (state.notificationPermission) {
                NotificationPermissionState.Enabled -> Text(stringResource(Res.string.notifications_enabled))
                NotificationPermissionState.NotEnabled -> Text(stringResource(Res.string.notifications_not_enabled))
                else -> Unit
            }
            Button(
                enabled = state.notificationPermission == NotificationPermissionState.Enabled,
                onClick = { onAction(GreetingAction.SendTestNotification) },
            ) {
                Text(stringResource(Res.string.send_test_notification))
            }
        }
        Button(onClick = { onAction(GreetingAction.ShowTestSnackbar) }) {
            Text(stringResource(Res.string.show_test_snackbar))
        }
        Button(onClick = { onAction(GreetingAction.ShowDynamicTestSnackbar) }) {
            Text(stringResource(Res.string.show_dynamic_test_snackbar))
        }
        AnimatedVisibility(state.isVisible) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painterResource(Res.drawable.compose_multiplatform), contentDescription = null)
                Text("Compose: ${state.message}")
            }
        }
    }
}
