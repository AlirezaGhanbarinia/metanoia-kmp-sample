package com.metanoia.app.feature.greeting

import androidx.compose.runtime.Immutable
import androidx.lifecycle.viewModelScope
import com.metanoia.app.domain.greeting.usecase.GetGreetingUseCase
import com.metanoia.app.feature.resources.Res
import com.metanoia.app.feature.resources.dynamic_test_snackbar_message
import com.metanoia.app.feature.resources.test_snackbar_message
import com.metanoia.app.presentation.mvi.MVIViewModel
import com.metanoia.app.presentation.snackbar.SnackbarMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

class GreetingViewModel(
    private val getGreeting: GetGreetingUseCase
) : MVIViewModel<GreetingUiState, GreetingAction, GreetingSideEffect>() {
    private val dynamicSnackbarClicks = Channel<Unit>(Channel.UNLIMITED)

    init {
        viewModelScope.launch {
            var clickCount = 0
            dynamicSnackbarClicks.consumeEach {
                clickCount++
                val message = getString(Res.string.dynamic_test_snackbar_message, clickCount)
                postSideEffect(GreetingSideEffect.ShowSnackbar(message))
            }
        }
    }

    override fun initialState(): GreetingUiState = GreetingUiState(
        message = "", isVisible = false, notificationPermission = NotificationPermissionState.Unavailable,
    )

    override fun onAction(action: GreetingAction) {
        when (action) {
            GreetingAction.Toggle -> {
                if (getState().isVisible) {
                    updateState { copy(isVisible = false) }
                } else {
                    val greeting = getGreeting()
                    updateState { copy(message = greeting, isVisible = true) }
                }
            }
            GreetingAction.NotificationPermissionAvailable -> {
                if (getState().notificationPermission == NotificationPermissionState.Unavailable) {
                    updateState { copy(notificationPermission = NotificationPermissionState.Ready) }
                }
            }
            GreetingAction.EnableNotifications -> requestNotificationPermission()
            GreetingAction.SendTestNotification -> {
                if (getState().notificationPermission == NotificationPermissionState.Enabled) {
                    postSideEffect(GreetingSideEffect.ShowTestNotification)
                }
            }
            GreetingAction.ShowTestSnackbar -> {
                postSideEffect(GreetingSideEffect.ShowSnackbar(Res.string.test_snackbar_message))
            }
            GreetingAction.ShowDynamicTestSnackbar -> {
                dynamicSnackbarClicks.trySend(Unit)
            }
            is GreetingAction.NotificationPermissionResult -> {
                val permission = if (action.enabled) {
                    NotificationPermissionState.Enabled
                } else {
                    NotificationPermissionState.NotEnabled
                }
                updateState { copy(notificationPermission = permission) }
            }
        }
    }

    private fun requestNotificationPermission() {
        val permission = getState().notificationPermission
        if (permission == NotificationPermissionState.Unavailable ||
            permission == NotificationPermissionState.Requesting
        ) {
            return
        }
        updateState { copy(notificationPermission = NotificationPermissionState.Requesting) }
        postSideEffect(GreetingSideEffect.RequestNotificationPermission)
    }
}

@Immutable
sealed interface GreetingAction {
    data object Toggle : GreetingAction
    data object NotificationPermissionAvailable : GreetingAction
    data object EnableNotifications : GreetingAction
    data object SendTestNotification : GreetingAction
    data object ShowTestSnackbar : GreetingAction
    data object ShowDynamicTestSnackbar : GreetingAction
    data class NotificationPermissionResult(val enabled: Boolean) : GreetingAction
}

@Immutable
sealed interface GreetingSideEffect {
    data object RequestNotificationPermission : GreetingSideEffect
    data object ShowTestNotification : GreetingSideEffect
    data class ShowSnackbar(val message: SnackbarMessage) : GreetingSideEffect {
        constructor(message: String) : this(SnackbarMessage.Text(message))
        constructor(message: StringResource) : this(SnackbarMessage.Resource(message))
    }
}

@Immutable
data class GreetingUiState(
    val message: String,
    val isVisible: Boolean,
    val notificationPermission: NotificationPermissionState,
)

enum class NotificationPermissionState {
    Unavailable,
    Ready,
    Requesting,
    Enabled,
    NotEnabled,
}
