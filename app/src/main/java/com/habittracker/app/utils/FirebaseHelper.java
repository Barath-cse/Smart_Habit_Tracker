package com.habittracker.app.utils;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.habittracker.app.models.Habit;
import com.habittracker.app.models.HabitLog;
import com.habittracker.app.models.User;

import java.util.List;

/**
 * Centralized Firebase helper for all Firestore CRUD operations.
 *
 * Firestore structure:
 *   users/{uid}
 *   users/{uid}/habits/{habitId}
 *   users/{uid}/habits/{habitId}/logs/{logId}
 */
public class FirebaseHelper {

    private static final String TAG = "FirebaseHelper";

    // ─── Collection / Document Keys ──────────────────────────────────────────────
    private static final String COL_USERS  = "users";
    private static final String COL_HABITS = "habits";
    private static final String COL_LOGS   = "logs";

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    // ─── Callbacks ────────────────────────────────────────────────────────────────

    public interface OnSuccessListener { void onSuccess(); }
    public interface OnFailureListener { void onFailure(Exception e); }
    public interface OnHabitsLoadedListener { void onLoaded(List<Habit> habits); }
    public interface OnLogsLoadedListener   { void onLoaded(List<HabitLog> logs); }
    public interface OnUserLoadedListener   { void onLoaded(User user); }

    // ─── Singleton ────────────────────────────────────────────────────────────────

    private static FirebaseHelper instance;

    public static FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    private FirebaseHelper() {
        db   = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    // ─── Auth helpers ─────────────────────────────────────────────────────────────

    /** Returns the currently signed-in Firebase user, or null. */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    // ─── User CRUD ────────────────────────────────────────────────────────────────

    /** Saves a new user document to Firestore. */
    public void saveUser(User user, OnSuccessListener onSuccess, OnFailureListener onFailure) {
        db.collection(COL_USERS)
                .document(user.getUid())
                .set(user)
                .addOnSuccessListener(aVoid -> onSuccess.onSuccess())
                .addOnFailureListener(e -> {
                    Log.e(TAG, "saveUser failed", e);
                    onFailure.onFailure(e);
                });
    }

    /** Fetches the User document for the given uid. */
    public void getUser(String uid, OnUserLoadedListener onLoaded, OnFailureListener onFailure) {
        db.collection(COL_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        User user = doc.toObject(User.class);
                        onLoaded.onLoaded(user);
                    } else {
                        onLoaded.onLoaded(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "getUser failed", e);
                    onFailure.onFailure(e);
                });
    }

    /** Updates specific fields of a user document. */
    public void updateUserField(String uid, String field, Object value,
                                OnSuccessListener onSuccess, OnFailureListener onFailure) {
        db.collection(COL_USERS)
                .document(uid)
                .update(field, value)
                .addOnSuccessListener(aVoid -> onSuccess.onSuccess())
                .addOnFailureListener(onFailure::onFailure);
    }

    // ─── Habit CRUD ───────────────────────────────────────────────────────────────

    /** Adds a new habit for the current user. The Firestore-generated ID is set on the object. */
    public void addHabit(Habit habit, OnSuccessListener onSuccess, OnFailureListener onFailure) {
        String uid = getCurrentUserId();
        if (uid == null) { onFailure.onFailure(new Exception("Not authenticated")); return; }

        db.collection(COL_USERS).document(uid)
                .collection(COL_HABITS)
                .add(habit)
                .addOnSuccessListener(docRef -> {
                    habit.setId(docRef.getId());
                    // Save the generated ID back into the document
                    docRef.update("id", docRef.getId());
                    onSuccess.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "addHabit failed", e);
                    onFailure.onFailure(e);
                });
    }

    /** Updates an existing habit document. */
    public void updateHabit(Habit habit, OnSuccessListener onSuccess, OnFailureListener onFailure) {
        String uid = getCurrentUserId();
        if (uid == null) { onFailure.onFailure(new Exception("Not authenticated")); return; }

        db.collection(COL_USERS).document(uid)
                .collection(COL_HABITS)
                .document(habit.getId())
                .set(habit)
                .addOnSuccessListener(aVoid -> onSuccess.onSuccess())
                .addOnFailureListener(onFailure::onFailure);
    }

    /** Deletes a habit and all its logs. */
    public void deleteHabit(String habitId, OnSuccessListener onSuccess, OnFailureListener onFailure) {
        String uid = getCurrentUserId();
        if (uid == null) { onFailure.onFailure(new Exception("Not authenticated")); return; }

        db.collection(COL_USERS).document(uid)
                .collection(COL_HABITS)
                .document(habitId)
                .delete()
                .addOnSuccessListener(aVoid -> onSuccess.onSuccess())
                .addOnFailureListener(onFailure::onFailure);
    }

    /** Fetches all habits for the current user, ordered by creation time. */
    public void getHabits(OnHabitsLoadedListener onLoaded, OnFailureListener onFailure) {
        String uid = getCurrentUserId();
        if (uid == null) { onFailure.onFailure(new Exception("Not authenticated")); return; }

        db.collection(COL_USERS).document(uid)
                .collection(COL_HABITS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Habit> habits = querySnapshot.toObjects(Habit.class);
                    onLoaded.onLoaded(habits);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "getHabits failed", e);
                    onFailure.onFailure(e);
                });
    }

    // ─── Habit Log CRUD ───────────────────────────────────────────────────────────

    /** Adds a log entry for a habit completion. */
    public void addHabitLog(String habitId, HabitLog log,
                            OnSuccessListener onSuccess, OnFailureListener onFailure) {
        String uid = getCurrentUserId();
        if (uid == null) { onFailure.onFailure(new Exception("Not authenticated")); return; }

        db.collection(COL_USERS).document(uid)
                .collection(COL_HABITS).document(habitId)
                .collection(COL_LOGS)
                .add(log)
                .addOnSuccessListener(docRef -> {
                    log.setId(docRef.getId());
                    onSuccess.onSuccess();
                })
                .addOnFailureListener(onFailure::onFailure);
    }

    /** Fetches the last N logs for a specific habit (for AI analysis). */
    public void getHabitLogs(String habitId, int limit,
                             OnLogsLoadedListener onLoaded, OnFailureListener onFailure) {
        String uid = getCurrentUserId();
        if (uid == null) { onFailure.onFailure(new Exception("Not authenticated")); return; }

        db.collection(COL_USERS).document(uid)
                .collection(COL_HABITS).document(habitId)
                .collection(COL_LOGS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<HabitLog> logs = querySnapshot.toObjects(HabitLog.class);
                    onLoaded.onLoaded(logs);
                })
                .addOnFailureListener(onFailure::onFailure);
    }
}
