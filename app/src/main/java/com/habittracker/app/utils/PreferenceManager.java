package com.habittracker.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Wrapper around SharedPreferences for storing user session and app settings.
 */
public class PreferenceManager {

    private static final String PREF_NAME        = "SmartHabitTrackerPrefs";
    private static final String KEY_USER_ID      = "userId";
    private static final String KEY_USER_NAME    = "userName";
    private static final String KEY_USER_EMAIL   = "userEmail";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_DARK_MODE    = "darkMode";
    private static final String KEY_NOTIF_ENABLE = "notificationsEnabled";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        prefs  = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ─── Session ─────────────────────────────────────────────────────────────────

    public void saveUserSession(String userId, String name, String email) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public void clearSession() {
        editor.clear().apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, "");
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    // ─── Settings ────────────────────────────────────────────────────────────────

    public boolean isDarkMode() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkMode(boolean enabled) {
        editor.putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public boolean isNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIF_ENABLE, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIF_ENABLE, enabled).apply();
    }
}
