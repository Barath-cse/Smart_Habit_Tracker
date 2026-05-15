package com.habittracker.app.models;

/**
 * Habit model representing a single trackable habit.
 * Stored in Firestore under "users/{uid}/habits/{habitId}".
 */
public class Habit {

    // ─── Habit Categories ───────────────────────────────────────────────────────
    public static final String CATEGORY_HEALTH      = "Health";
    public static final String CATEGORY_STUDY       = "Study";
    public static final String CATEGORY_FITNESS     = "Fitness";
    public static final String CATEGORY_PRODUCTIVITY = "Productivity";
    public static final String CATEGORY_READING     = "Reading";

    private String id;
    private String userId;
    private String name;
    private String description;
    private String category;

    /** Reminder time stored as "HH:mm" 24-hour string, e.g. "08:30" */
    private String reminderTime;

    /** Whether daily reminder notifications are enabled */
    private boolean reminderEnabled;

    /** Current active streak (consecutive days completed) */
    private int currentStreak;

    /** Best ever streak achieved */
    private int longestStreak;

    /** Total times completed across all time */
    private int totalCompletions;

    /** Timestamp of habit creation */
    private long createdAt;

    /** Last date this habit was marked complete — stored as "yyyy-MM-dd" */
    private String lastCompletedDate;

    /** Whether the habit is marked complete today (transient, not persisted) */
    private boolean completedToday;

    // Required empty constructor for Firestore
    public Habit() {}

    public Habit(String userId, String name, String description,
                 String category, String reminderTime, boolean reminderEnabled) {
        this.userId = userId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.reminderTime = reminderTime;
        this.reminderEnabled = reminderEnabled;
        this.currentStreak = 0;
        this.longestStreak = 0;
        this.totalCompletions = 0;
        this.createdAt = System.currentTimeMillis();
    }

    // ─── Getters ────────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getReminderTime() { return reminderTime; }
    public boolean isReminderEnabled() { return reminderEnabled; }
    public int getCurrentStreak() { return currentStreak; }
    public int getLongestStreak() { return longestStreak; }
    public int getTotalCompletions() { return totalCompletions; }
    public long getCreatedAt() { return createdAt; }
    public String getLastCompletedDate() { return lastCompletedDate; }
    public boolean isCompletedToday() { return completedToday; }

    // ─── Setters ────────────────────────────────────────────────────────────────

    public void setId(String id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setCategory(String category) { this.category = category; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    public void setLongestStreak(int longestStreak) { this.longestStreak = longestStreak; }
    public void setTotalCompletions(int totalCompletions) { this.totalCompletions = totalCompletions; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public void setLastCompletedDate(String lastCompletedDate) { this.lastCompletedDate = lastCompletedDate; }
    public void setCompletedToday(boolean completedToday) { this.completedToday = completedToday; }

    /**
     * Returns a color resource name string for the given category.
     */
    public static int getCategoryColor(String category) {
        switch (category) {
            case CATEGORY_HEALTH:      return 0xFF4CAF50; // Green
            case CATEGORY_STUDY:       return 0xFF2196F3; // Blue
            case CATEGORY_FITNESS:     return 0xFFFF5722; // Deep Orange
            case CATEGORY_PRODUCTIVITY:return 0xFF9C27B0; // Purple
            case CATEGORY_READING:     return 0xFFFF9800; // Orange
            default:                   return 0xFF607D8B; // Blue Grey
        }
    }

    /**
     * Returns an emoji icon for the given category.
     */
    public static String getCategoryEmoji(String category) {
        switch (category) {
            case CATEGORY_HEALTH:      return "💊";
            case CATEGORY_STUDY:       return "📚";
            case CATEGORY_FITNESS:     return "🏋️";
            case CATEGORY_PRODUCTIVITY:return "⚡";
            case CATEGORY_READING:     return "📖";
            default:                   return "✅";
        }
    }
}
