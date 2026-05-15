package com.habittracker.app.utils;

import com.habittracker.app.models.Habit;

/**
 * Calculates and updates streak counts for a given Habit.
 * Streak rules:
 *  - A streak increments when the habit is completed on consecutive days.
 *  - If a day is missed (gap > 1 day), the current streak resets to 1.
 *  - Longest streak is updated whenever the current streak exceeds it.
 */
public class StreakCalculator {

    /**
     * Call this when a habit is marked as completed today.
     *
     * @param habit            The habit being completed.
     * @param todayDate        Today's date as "yyyy-MM-dd".
     */
    public static void markCompleted(Habit habit, String todayDate) {
        String lastDate = habit.getLastCompletedDate();

        if (lastDate == null || lastDate.isEmpty()) {
            // First ever completion
            habit.setCurrentStreak(1);
        } else if (lastDate.equals(todayDate)) {
            // Already marked complete today — no change to streak
            return;
        } else {
            String yesterday = DateUtils.getYesterdayDate();
            if (lastDate.equals(yesterday)) {
                // Consecutive day — extend streak
                habit.setCurrentStreak(habit.getCurrentStreak() + 1);
            } else {
                // Gap detected — reset streak
                habit.setCurrentStreak(1);
            }
        }

        // Update longest streak if current exceeds it
        if (habit.getCurrentStreak() > habit.getLongestStreak()) {
            habit.setLongestStreak(habit.getCurrentStreak());
        }

        // Record last completion date and total count
        habit.setLastCompletedDate(todayDate);
        habit.setTotalCompletions(habit.getTotalCompletions() + 1);
        habit.setCompletedToday(true);
    }

    /**
     * Checks if the habit has a missed day (not completed yesterday).
     * If so, resets the current streak to 0.
     *
     * @param habit     The habit to check.
     * @param todayDate Today's date as "yyyy-MM-dd".
     */
    public static void checkForMissedDay(Habit habit, String todayDate) {
        String lastDate = habit.getLastCompletedDate();
        if (lastDate == null || lastDate.isEmpty()) return;
        if (lastDate.equals(todayDate)) return; // already done today

        String yesterday = DateUtils.getYesterdayDate();
        if (!lastDate.equals(yesterday) && !lastDate.equals(todayDate)) {
            // Missed at least one day — streak broken
            habit.setCurrentStreak(0);
        }
    }

    /**
     * Returns a motivational message based on the current streak count.
     */
    public static String getStreakMotivation(int streak) {
        if (streak == 0)  return "Start your journey today! 🚀";
        if (streak == 1)  return "Great start! Keep it up! 💪";
        if (streak < 7)   return "You're on a " + streak + "-day streak! 🔥";
        if (streak < 30)  return streak + " days strong! You're unstoppable! ⚡";
        if (streak < 100) return "Incredible! " + streak + " days of consistency! 🏆";
        return "Legendary " + streak + "-day streak! 🌟";
    }
}
