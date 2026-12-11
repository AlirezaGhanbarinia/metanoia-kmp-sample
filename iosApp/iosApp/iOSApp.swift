import SwiftUI
import Shared
import UserNotifications

@main
struct iOSApp: App {
    private static let notificationDelegate = NotificationDelegate()

    init() {
        KoinBootstrapKt.initializeKoin()
        UNUserNotificationCenter.current().delegate = Self.notificationDelegate
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

private final class NotificationDelegate: NSObject, UNUserNotificationCenterDelegate {
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification
    ) async -> UNNotificationPresentationOptions {
        [.banner, .list]
    }
}
