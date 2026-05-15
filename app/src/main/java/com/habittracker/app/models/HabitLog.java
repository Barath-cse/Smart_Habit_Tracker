package com.habittracker.app.models;

/**
 * HabitLog records a single completion event for a habit on a given date.
 * Stored in Firestore under "users/{uid}/habits/{habitId}/logs/{logId}".
 */
public class HabitLog {

    private String id;
    private String habitId;

    /** Date of this log entry, stored as "yyyy-MM-dd" */
    private String date;

    /** Whether the habit was completed on this date */
    private boolean completed;

    /** Hour of day (0-23) when the habit was completed — used by AI engine */
    private int completedHour;

    private long timestamp;

    // Required empty constructor for Firestore
    public HabitLog() {}

    public HabitLog(String habitId, String date, boolean completed, int completedHour) {
        this.habitId = habitId;
        this.date = date;
        this.completed = completed;
        this.completedHour = completedHour;
        this.timestamp = System.currentTimeMillis();
    }

    // ─── Getters ────────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getHabitId() { return habitId; }
    public String getDate() { return date; }
    public boolean isCompleted() { return completed; }
    public int getCompletedHour() { return completedHour; }
    public long getTimestamp() { return timestamp; }

    // ─── Setters ────────────────────────────────────────────────────────────────

    public void setId(String id) { this.id = id; }
    public void setHabitId(String habitId) { this.habitId = habitId; }
    public void setDate(String date) { this.date = date; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setCompletedHour(int completedHour) { this.completedHour = completedHour; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
