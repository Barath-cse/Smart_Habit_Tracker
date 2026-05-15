package com.habittracker.app.notifications;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

/**
 * Firebase Cloud Messaging service for receiving push notifications.
 * Handles foreground message display and FCM token refresh.
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // Ensure channel exists
        NotificationHelper.createNotificationChannel(this);

        // Handle notification payload
        if (remoteMessage.getNotification() != null) {
            String title = remoteMessage.getNotification().getTitle();
            String body  = remoteMessage.getNotification().getBody();
            Log.d(TAG, "Message received: " + title + " / " + body);
            // Display using NotificationHelper
            NotificationHelper.showReminderNotification(
                    this,
                    body != null ? body : "Your daily habit reminder",
                    "fcm_" + System.currentTimeMillis()
            );
        }
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        // In a production app, send this token to your backend / Firestore
        Log.d(TAG, "FCM token refreshed: " + token);
    }
}
