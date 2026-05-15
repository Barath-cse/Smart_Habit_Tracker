package com.habittracker.app.notifications;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.habittracker.app.R;
import com.habittracker.app.activities.MainActivity;
import com.habittracker.app.models.Habit;

import java.util.Calendar;

/**
 * Helper class for creating notification channels and scheduling habit reminders.
 * Uses AlarmManager for exact alarms on API 23+ and NotificationCompat for compatibility.
 */
public class NotificationHelper {

    public static final String CHANNEL_ID   = "habit_reminders";
    public static final String CHANNEL_NAME = "Habit Reminders";
    public static final String EXTRA_HABIT_NAME    = "habit_name";
    public static final String EXTRA_HABIT_ID      = "habit_id";
    public static final String EXTRA_REMINDER_TIME = "reminder_time";

    /**
     * Creates the notification channel for Android 8.0+.
     * Safe to call multiple times — subsequent calls are no-ops.
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Daily reminders for your habits");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 200, 500});

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Schedules a daily repeating alarm for a habit reminder.
     *
     * @param context     Application context.
     * @param habit       The habit to schedule.
     * @param requestCode Unique request code (use hash of habit ID).
     */
    public static void scheduleReminder(Context context, Habit habit, int requestCode) {
        if (!habit.isReminderEnabled() || habit.getReminderTime() == null) return;

        // Parse "HH:mm" time string
        String[] timeParts = habit.getReminderTime().split(":");
        if (timeParts.length != 2) return;

        int hour   = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);

        // Build the PendingIntent for the broadcast receiver
        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        intent.setAction("com.habittracker.REMINDER_ACTION");
        intent.putExtra(EXTRA_HABIT_NAME, habit.getName());
        intent.putExtra(EXTRA_HABIT_ID, habit.getId());
        intent.putExtra(EXTRA_REMINDER_TIME, habit.getReminderTime());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Set the calendar to the next occurrence of this time
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // If the time has already passed today, schedule for tomorrow
        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DATE, 1);
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            // Check for exact alarm permission on Android 12+ (API 31+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    // Fallback to inexact if permission not granted
                    alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                    return;
                }
            }

            // Use setExactAndAllowWhileIdle for precise timing even in Doze mode.
            // Note: This is a one-time alarm, so we must reschedule it in ReminderBroadcastReceiver.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            }
        }
    }

    /**
     * Cancels a previously scheduled reminder for a habit.
     */
    public static void cancelReminder(Context context, int requestCode) {
        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        intent.setAction("com.habittracker.REMINDER_ACTION");

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    /**
     * Shows an immediate notification for a habit reminder.
     * Called by ReminderBroadcastReceiver.
     */
    public static void showReminderNotification(Context context, String habitName, String habitId) {
        Intent tapIntent = new Intent(context, MainActivity.class);
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                habitId.hashCode(),
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("⏰ Habit Reminder")
                .setContentText("Time to complete: " + habitName)
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Don't break your streak! Time to complete: " + habitName + " 🔥"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVibrate(new long[]{0, 500, 200, 500});

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            // Use habit ID hash as notification ID for uniqueness
            manager.notify(habitId.hashCode(), builder.build());
        }
    }
}
