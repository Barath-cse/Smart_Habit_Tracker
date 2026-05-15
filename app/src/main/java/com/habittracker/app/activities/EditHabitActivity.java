package com.habittracker.app.activities;

import android.app.TimePickerDialog;
import android.content.Intent;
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
import java.util.List;
import java.util.Locale;

/**
 * EditHabitActivity — Pre-fills the form with existing habit data,
 * then updates Firestore on save.
 */
public class EditHabitActivity extends AppCompatActivity {

    public static final String EXTRA_HABIT_ID       = "habit_id";
    public static final String EXTRA_HABIT_NAME     = "habit_name";
    public static final String EXTRA_HABIT_DESC     = "habit_desc";
    public static final String EXTRA_HABIT_CATEGORY = "habit_category";
    public static final String EXTRA_REMINDER_TIME  = "reminder_time";
    public static final String EXTRA_REMINDER_ON    = "reminder_on";

    private EditText etHabitName, etDescription;
    private RecyclerView rvCategories;
    private SwitchCompat switchReminder;
    private TextView tvReminderTime;
    private Button btnPickTime, btnUpdate;
    private ProgressBar progressBar;
    private ImageButton btnBack;

    private CategoryAdapter categoryAdapter;
    private String selectedTime = "08:00";
    private String habitId;

    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_habit);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews();
        setupCategorySelector();
        prefillForm();
        setupClickListeners();
    }

    private void initViews() {
        etHabitName    = findViewById(R.id.etHabitName);
        etDescription  = findViewById(R.id.etDescription);
        rvCategories   = findViewById(R.id.rvCategories);
        switchReminder = findViewById(R.id.switchReminder);
        tvReminderTime = findViewById(R.id.tvReminderTime);
        btnPickTime    = findViewById(R.id.btnPickTime);
        btnUpdate      = findViewById(R.id.btnUpdate);
        progressBar    = findViewById(R.id.progressBar);
        btnBack        = findViewById(R.id.btnBack);
    }

    private void setupCategorySelector() {
        List<String> categories = Arrays.asList(
                Habit.CATEGORY_HEALTH, Habit.CATEGORY_STUDY,
                Habit.CATEGORY_FITNESS, Habit.CATEGORY_PRODUCTIVITY, Habit.CATEGORY_READING
        );

        categoryAdapter = new CategoryAdapter(this, categories, c -> {});

        rvCategories.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);
    }

    /** Reads extras from the launching intent and fills in the form. */
    private void prefillForm() {
        Intent intent = getIntent();
        habitId = intent.getStringExtra(EXTRA_HABIT_ID);

        etHabitName.setText(intent.getStringExtra(EXTRA_HABIT_NAME));
        etDescription.setText(intent.getStringExtra(EXTRA_HABIT_DESC));

        String category = intent.getStringExtra(EXTRA_HABIT_CATEGORY);
        if (category != null) categoryAdapter.setSelectedCategory(category);

        boolean reminderOn = intent.getBooleanExtra(EXTRA_REMINDER_ON, false);
        switchReminder.setChecked(reminderOn);
        toggleReminderViews(reminderOn);

        String reminderTime = intent.getStringExtra(EXTRA_REMINDER_TIME);
        if (reminderTime != null) {
            selectedTime = reminderTime;
            tvReminderTime.setText(
                    com.habittracker.app.utils.DateUtils.formatTimeForDisplay(selectedTime));
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        switchReminder.setOnCheckedChangeListener((btn, isChecked) -> toggleReminderViews(isChecked));
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnUpdate.setOnClickListener(v -> updateHabit());
    }

    private void toggleReminderViews(boolean show) {
        tvReminderTime.setVisibility(show ? View.VISIBLE : View.GONE);
        btnPickTime.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showTimePicker() {
        String[] parts = selectedTime.split(":");
        int hour   = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        new TimePickerDialog(this, (view, h, m) -> {
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d", h, m);
            tvReminderTime.setText(
                    com.habittracker.app.utils.DateUtils.formatTimeForDisplay(selectedTime));
        }, hour, minute, false).show();
    }

    private void updateHabit() {
        String name        = etHabitName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etHabitName.setError("Habit name is required");
            etHabitName.requestFocus();
            return;
        }

        boolean reminderEnabled = switchReminder.isChecked();
        String userId  = firebaseHelper.getCurrentUserId();
        String category = categoryAdapter.getSelectedCategory();

        Habit updated = new Habit(userId, name, description, category,
                reminderEnabled ? selectedTime : null, reminderEnabled);
        updated.setId(habitId);

        showLoading(true);

        // Cancel old alarm before rescheduling
        NotificationHelper.cancelReminder(this, habitId.hashCode());

        firebaseHelper.updateHabit(updated,
                () -> {
                    showLoading(false);
                    if (reminderEnabled) {
                        NotificationHelper.scheduleReminder(this, updated, habitId.hashCode());
                    }
                    Toast.makeText(this, "Habit updated! ✅", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                },
                e -> {
                    showLoading(false);
                    Toast.makeText(this, "Update failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
        );
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnUpdate.setEnabled(!show);
    }
}
