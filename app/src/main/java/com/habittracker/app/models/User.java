package com.habittracker.app.models;

/**
 * User model representing an authenticated app user.
 * Stored in Firestore under collection "users/{uid}".
 */
public class User {

    private String uid;
    private String name;
    private String email;
    private String profileImageUrl;
    private long createdAt;

    // Required empty constructor for Firestore deserialization
    public User() {}

    public User(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.createdAt = System.currentTimeMillis();
    }

    // ─── Getters ────────────────────────────────────────────────────────────────

    public String getUid() { return uid; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public long getCreatedAt() { return createdAt; }

    // ─── Setters ────────────────────────────────────────────────────────────────

    public void setUid(String uid) { this.uid = uid; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
