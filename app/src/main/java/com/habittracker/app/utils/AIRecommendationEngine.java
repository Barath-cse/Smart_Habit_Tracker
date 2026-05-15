package com.habittracker.app.utils;

import com.habittracker.app.models.Habit;
import com.habittracker.app.models.HabitLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rule-based AI Recommendation Engine.
 *
 * Analyses past HabitLog records for a given habit to determine:
 *  - The most frequent hour at which the user completes the habit.
 *  - Personalized time-scheduling suggestions.
 *  - Consistency improvement alerts.
 *
 * This is a lightweight, offline engine — no network calls required.
 */
public class AIRecommendationEngine {

    /** Container for a single AI recommendation */
    public static class Recommendation {
        public final String title;
        public final String message;
        public final String emoji;
        public final String actionLabel; // Optional action label (e.g. "Schedule Now")

        public Recommendation(String title, String message, String emoji) {
            this(title, message, emoji, null);
        }

        public Recommendation(String title, String message, String emoji, String actionLabel) {
            this.title = title;
            this.message = message;
            this.emoji = emoji;
            this.actionLabel = actionLabel;
        }
    }

    /**
     * Generates a list of recommendations for all habits based on their logs.
     *
     * @param habits List of user's habits.
     * @param logs   Map of habitId → list of HabitLog entries.
     * @return       List of Recommendation objects.
     */
    public static List<Recommendation> generateRecommendations(
            List<Habit> habits, Map<String, List<HabitLog>> logs) {

        List<Recommendation> recommendations = new ArrayList<>();

        for (Habit habit : habits) {
            List<HabitLog> habitLogs = logs.getOrDefault(habit.getId(), new ArrayList<>());

            // ── Best time suggestion ────────────────────────────────────────────
            int bestHour = findBestCompletionHour(habitLogs);
            if (bestHour >= 0) {
                String timeLabel = formatHour(bestHour);
                recommendations.add(new Recommendation(
                        "Best Time for \"" + habit.getName() + "\"",
                        "You complete this habit most often at " + timeLabel +
                                ". Schedule it at this time for best results.",
                        getCategoryEmoji(habit.getCategory()),
                        "Schedule Now ⏰"
                ));
            }

            // ── Streak motivator ────────────────────────────────────────────────
            if (habit.getCurrentStreak() > 0 && habit.getCurrentStreak() < 7) {
                recommendations.add(new Recommendation(
                        "Keep Your Streak Going!",
                        "You're on a " + habit.getCurrentStreak() +
                                "-day streak for \"" + habit.getName() +
                                "\". Don't break the chain! 🔥",
                        "🔥"
                ));
            }

            // ── Consistency alert ───────────────────────────────────────────────
            if (habit.getCurrentStreak() == 0 && habit.getTotalCompletions() > 0) {
                recommendations.add(new Recommendation(
                        "Consistency Alert",
                        "Your streak for \"" + habit.getName() +
                                "\" has been broken. Restart today to rebuild momentum.",
                        "⚠️"
                ));
            }

            // ── Category-specific advice ────────────────────────────────────────
            Recommendation categoryAdvice = getCategoryAdvice(habit);
            if (categoryAdvice != null) {
                recommendations.add(categoryAdvice);
            }
        }

        // ── General wellness tips ───────────────────────────────────────────────
        recommendations.add(new Recommendation(
                "Sleep Improvement Tip",
                "Maintain a consistent sleep schedule. Going to bed and waking up " +
                        "at the same time every day improves habit consistency by 40%.",
                "😴"
        ));

        recommendations.add(new Recommendation(
                "Habit Stacking",
                "Link a new habit to an existing one. For example: After brushing " +
                        "your teeth, immediately read for 10 minutes.",
                "🔗"
        ));

        return recommendations;
    }

    /**
     * Finds the hour-of-day (0-23) at which the user most frequently completes a habit.
     * Returns -1 if there is insufficient data (< 3 completions).
     */
    private static int findBestCompletionHour(List<HabitLog> logs) {
        Map<Integer, Integer> hourCount = new HashMap<>();

        for (HabitLog log : logs) {
            if (log.isCompleted()) {
                int hour = log.getCompletedHour();
                hourCount.put(hour, hourCount.getOrDefault(hour, 0) + 1);
            }
        }

        if (hourCount.size() < 3) return -1; // Not enough data

        int bestHour = -1;
        int maxCount = 0;
        for (Map.Entry<Integer, Integer> entry : hourCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                bestHour = entry.getKey();
            }
        }
        return bestHour;
    }

    /**
     * Converts a 24-hour integer to a human-readable AM/PM string.
     */
    private static String formatHour(int hour) {
        if (hour == 0)  return "12:00 AM";
        if (hour < 12)  return hour + ":00 AM";
        if (hour == 12) return "12:00 PM";
        return (hour - 12) + ":00 PM";
    }

    /**
     * Returns a category-specific recommendation for a habit.
     */
    private static Recommendation getCategoryAdvice(Habit habit) {
        switch (habit.getCategory()) {
            case Habit.CATEGORY_STUDY:
                return new Recommendation(
                        "Study Optimization",
                        "Studies show that studying in the evening (6–9 PM) improves " +
                                "memory retention. Try scheduling \"" + habit.getName() + "\" during this window.",
                        "📚"
                );
            case Habit.CATEGORY_FITNESS:
                return new Recommendation(
                        "Workout Timing",
                        "Morning workouts (6–8 AM) boost metabolism throughout the day. " +
                                "Consider moving \"" + habit.getName() + "\" to the morning.",
                        "🏋️"
                );
            case Habit.CATEGORY_HEALTH:
                return new Recommendation(
                        "Health Habit Tip",
                        "Consistency is key for health habits. Try attaching \"" +
                                habit.getName() + "\" to a meal time to make it automatic.",
                        "💊"
                );
            case Habit.CATEGORY_READING:
                return new Recommendation(
                        "Reading Habit Tip",
                        "Reading before bed improves sleep quality and knowledge retention. " +
                                "Set aside 20 minutes before sleeping for \"" + habit.getName() + "\".",
                        "📖"
                );
            case Habit.CATEGORY_PRODUCTIVITY:
                return new Recommendation(
                        "Peak Productivity Hours",
                        "Most people experience peak focus between 9 AM and 12 PM. " +
                                "Schedule \"" + habit.getName() + "\" during this window for maximum output.",
                        "⚡"
                );
            default:
                return null;
        }
    }

    /** Emoji mapping for habit categories */
    private static String getCategoryEmoji(String category) {
        return Habit.getCategoryEmoji(category);
    }
}
