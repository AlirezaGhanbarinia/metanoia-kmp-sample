package com.metanoia.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.metanoia.app.feature.greeting.GreetingAction
import com.metanoia.app.feature.greeting.GreetingSideEffect
import com.metanoia.app.feature.greeting.GreetingViewModel
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

fun MainViewController() = ComposeUIViewController {
    val greetingViewModel = koinViewModel<GreetingViewModel>()
    val lifecycleOwner = LocalLifecycleOwner.current
    val appSnackbar = remember { AppSnackbar() }

    LaunchedEffect(greetingViewModel, lifecycleOwner, appSnackbar) {
        greetingViewModel.sendAction(GreetingAction.NotificationPermissionAvailable)
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            greetingViewModel.sideEffects.collect { effect ->
                when (effect) {
                    GreetingSideEffect.RequestNotificationPermission -> {
                        requestNotificationPermission(greetingViewModel::sendAction)
                    }
                    GreetingSideEffect.ShowTestNotification -> showTestNotification()
                    is GreetingSideEffect.ShowSnackbar -> launch { appSnackbar.showSnackbar(effect.message) }
                }
            }
        }
    }

    CompositionLocalProvider(LocalAppSnackbar provides appSnackbar) {
        App()
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun showTestNotification() {
    val content = UNMutableNotificationContent()
    content.setTitle("Metanoia test notification")
    content.setBody("This is a local notification.")
    val request = UNNotificationRequest.requestWithIdentifier("test_notification", content, null)
    UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request, null)
}

@OptIn(ExperimentalForeignApi::class)
private fun requestNotificationPermission(onResult: (GreetingAction.NotificationPermissionResult) -> Unit) {
    UNUserNotificationCenter.currentNotificationCenter()
        .requestAuthorizationWithOptions(UNAuthorizationOptionAlert) { granted, error ->
            dispatch_async(dispatch_get_main_queue()) {
                onResult(GreetingAction.NotificationPermissionResult(enabled = granted && error == null))
            }
        }
}
