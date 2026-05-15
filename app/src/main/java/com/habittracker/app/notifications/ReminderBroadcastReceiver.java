package com.habittracker.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * BroadcastReceiver that fires when a scheduled habit alarm triggers.
 * Also handles BOOT_COMPLETED to reschedule alarms after device restart.
 */
public class ReminderBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (action == null) return;

        if (action.equals("com.habittracker.REMINDER_ACTION")) {
            // Extract habit info from the intent
            String habitName = intent.getStringExtra(NotificationHelper.EXTRA_HABIT_NAME);
            String habitId   = intent.getStringExtra(NotificationHelper.EXTRA_HABIT_ID);

            if (habitName != null && habitId != null) {
                // Ensure the notification channel exists before showing
                NotificationHelper.createNotificationChannel(context);
                NotificationHelper.showReminderNotification(context, habitName, habitId);

                // Since we used setExact, we MUST reschedule the alarm for the next day
                String reminderTime = intent.getStringExtra(NotificationHelper.EXTRA_REMINDER_TIME);
                if (reminderTime != null) {
                    com.habittracker.app.models.Habit nextHabit = new com.habittracker.app.models.Habit();
                    nextHabit.setId(habitId);
                    nextHabit.setName(habitName);
                    nextHabit.setReminderTime(reminderTime);
                    nextHabit.setReminderEnabled(true);
                    
                    NotificationHelper.scheduleReminder(context, nextHabit, habitId.hashCode());
                }
            }

        } else if (action.equals(Intent.ACTION_BOOT_COMPLETED)) {
            // Device restarted — reschedule all reminders from Firestore
            // This is handled via FirebaseHelper in a background thread
            rescheduleAllReminders(context);
        }
    }

    /**
     * After a device reboot, re-fetches habits from Firestore and reschedules alarms.
     */
    private void rescheduleAllReminders(Context context) {
        com.habittracker.app.utils.FirebaseHelper.getInstance()
                .getHabits(
                        habits -> {
                            for (com.habittracker.app.models.Habit habit : habits) {
                                if (habit.isReminderEnabled()) {
                                    NotificationHelper.scheduleReminder(
                                            context,
                                            habit,
                                            habit.getId().hashCode()
                                    );
                                }
                            }
                        },
                        e -> { /* silently ignore on boot */ }
                );
    }
}
