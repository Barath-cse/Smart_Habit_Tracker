package com.habittracker.app.activities;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import androidx.appcompat.widget.SwitchCompat;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.adapters.CategoryAdapter;
import com.habittracker.app.models.Habit;
import com.habittracker.app.notifications.NotificationHelper;
import com.habittracker.app.utils.FirebaseHelper;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * AddHabitActivity — Screen for creating a new habit.
 * Includes category selection, optional reminder time picker, and Firestore save.
 */
public class AddHabitActivity extends AppCompatActivity {

    // ─── UI ───────────────────────────────────────────────────────────────────────
    private EditText etHabitName, etDescription;
    private RecyclerView rvCategories;
    private SwitchCompat switchReminder;
    private TextView tvReminderTime;
    private Button btnPickTime, btnSave;
    private ProgressBar progressBar;
    private ImageButton btnBack;

    // ─── State ────────────────────────────────────────────────────────────────────
    private CategoryAdapter categoryAdapter;
    private String selectedTime = "08:00"; // Default reminder time
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews();
        setupCategorySelector();
        setupClickListeners();
    }

    private void initViews() {
        etHabitName    = findViewById(R.id.etHabitName);
        etDescription  = findViewById(R.id.etDescription);
        rvCategories   = findViewById(R.id.rvCategories);
        switchReminder = findViewById(R.id.switchReminder);
        tvReminderTime = findViewById(R.id.tvReminderTime);
        btnPickTime    = findViewById(R.id.btnPickTime);
        btnSave        = findViewById(R.id.btnSave);
        progressBar    = findViewById(R.id.progressBar);
        btnBack        = findViewById(R.id.btnBack);

        // Default: reminder off
        tvReminderTime.setText("08:00 AM");
        toggleReminderViews(false);
    }

    private void setupCategorySelector() {
        List<String> categories = Arrays.asList(
                Habit.CATEGORY_HEALTH,
                Habit.CATEGORY_STUDY,
                Habit.CATEGORY_FITNESS,
                Habit.CATEGORY_PRODUCTIVITY,
                Habit.CATEGORY_READING
        );

        categoryAdapter = new CategoryAdapter(this, categories,
                category -> { /* selection tracked inside adapter */ });

        rvCategories.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        switchReminder.setOnCheckedChangeListener((btn, isChecked) ->
                toggleReminderViews(isChecked));

        btnPickTime.setOnClickListener(v -> showTimePicker());

        btnSave.setOnClickListener(v -> saveHabit());
    }

    private void toggleReminderViews(boolean show) {
        tvReminderTime.setVisibility(show ? View.VISIBLE : View.GONE);
        btnPickTime.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * Opens a Material TimePickerDialog and stores the selected time.
     */
    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        int hour   = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);

        new TimePickerDialog(this, (view, h, m) -> {
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d", h, m);
            tvReminderTime.setText(com.habittracker.app.utils.DateUtils.formatTimeForDisplay(selectedTime));
        }, hour, minute, false).show();
    }

    /**
     * Validates form and saves the new habit to Firestore.
     */
    private void saveHabit() {
        String name        = etHabitName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etHabitName.setError("Habit name is required");
            etHabitName.requestFocus();
            return;
        }

        String userId   = firebaseHelper.getCurrentUserId();
        String category = categoryAdapter.getSelectedCategory();
        boolean reminderEnabled = switchReminder.isChecked();

        Habit habit = new Habit(userId, name, description, category,
                reminderEnabled ? selectedTime : null, reminderEnabled);

        showLoading(true);

        firebaseHelper.addHabit(habit,
                () -> {
                    showLoading(false);

                    // Schedule reminder alarm if enabled
                    if (reminderEnabled) {
                        NotificationHelper.scheduleReminder(
                                this, habit, habit.getId().hashCode());
                    }

                    Toast.makeText(this, "Habit added! 🎯", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                },
                e -> {
                    showLoading(false);
                    Toast.makeText(this, "Failed to save: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
        );
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!show);
    }
}
