package com.metanoia.app

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.metanoia.app.feature.greeting.GreetingAction
import com.metanoia.app.feature.greeting.GreetingSideEffect
import com.metanoia.app.feature.greeting.GreetingViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val greetingViewModel: GreetingViewModel by viewModel()
    private val appSnackbar = AppSnackbar()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            publishNotificationPermissionResult(granted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        greetingViewModel.sendAction(GreetingAction.NotificationPermissionAvailable)
        greetingViewModel.sideEffects.collectWhileStarted(this) { effect ->
            when (effect) {
                GreetingSideEffect.RequestNotificationPermission -> requestNotificationPermission()
                GreetingSideEffect.ShowTestNotification -> showTestNotification()
                is GreetingSideEffect.ShowSnackbar -> launch { appSnackbar.showSnackbar(effect.message) }
            }
        }

        setContent {
            CompositionLocalProvider(
                LocalViewModelStoreOwner provides this@MainActivity,
                LocalAppSnackbar provides appSnackbar,
            ) {
                App()
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            publishNotificationPermissionResult(runtimePermissionGranted = true)
        }
    }

    private fun publishNotificationPermissionResult(runtimePermissionGranted: Boolean) {
        val enabled = runtimePermissionGranted &&
            getSystemService(NotificationManager::class.java)?.areNotificationsEnabled() == true
        greetingViewModel.sendAction(GreetingAction.NotificationPermissionResult(enabled = enabled))
    }

    @Suppress("DEPRECATION")
    private fun showTestNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        if (manager == null || !manager.areNotificationsEnabled()) {
            greetingViewModel.sendAction(GreetingAction.NotificationPermissionResult(enabled = false))
            return
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    TEST_NOTIFICATION_CHANNEL, getString(R.string.test_notification_channel),
                    NotificationManager.IMPORTANCE_HIGH,
                ),
            )
            Notification.Builder(this, TEST_NOTIFICATION_CHANNEL)
        } else {
            Notification.Builder(this).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_SOUND)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(getString(R.string.test_notification_title))
            .setContentText(getString(R.string.test_notification_body))
            .build()
        manager.notify(TEST_NOTIFICATION_ID, notification)
    }

    private companion object {
        const val TEST_NOTIFICATION_CHANNEL = "test_notifications"
        const val TEST_NOTIFICATION_ID = 1
    }
}
