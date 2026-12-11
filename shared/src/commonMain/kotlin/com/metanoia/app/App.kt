package com.metanoia.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metanoia.app.feature.greeting.GreetingRoute
import com.metanoia.app.feature.greeting.GreetingUiState
import com.metanoia.app.feature.greeting.GreetingViewModel
import com.metanoia.app.feature.greeting.NotificationPermissionState
import com.metanoia.app.feature.home.HomeRoute
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    AppContent {
        GreetingApp()
    }
}

@Composable
internal fun GreetingApp() {
    val greetingViewModel = koinViewModel<GreetingViewModel>()
    val stateFlow = remember(greetingViewModel) { greetingViewModel.state }
    val state by stateFlow.collectAsStateWithLifecycle()
    AppContent {
        GreetingRoute(state = state, onAction = greetingViewModel::sendAction)
    }
}

@Composable
private fun AppContent(content: @Composable () -> Unit) {
    MaterialTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
            val snackbar = LocalAppSnackbar.current
            if (snackbar != null) {
                SnackbarHost(
                    hostState = snackbar.hostState,
                    modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding(),
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    val state = GreetingUiState(
        message = "", isVisible = false, notificationPermission = NotificationPermissionState.Ready,
    )
    AppContent {
        GreetingRoute(state = state, onAction = {})
    }
}
