package com.habittracker.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.habittracker.app.R;
import com.habittracker.app.activities.AddHabitActivity;
import com.habittracker.app.activities.EditHabitActivity;
import com.habittracker.app.activities.HabitDetailActivity;
import com.habittracker.app.adapters.HabitAdapter;
import com.habittracker.app.models.Habit;
import com.habittracker.app.models.HabitLog;
import com.habittracker.app.notifications.NotificationHelper;
import com.habittracker.app.utils.DateUtils;
import com.habittracker.app.utils.FirebaseHelper;
import com.habittracker.app.utils.StreakCalculator;

import java.util.ArrayList;
import java.util.List;

/**
 * HomeFragment — Displays today's habits list with completion toggle.
 * Handles add, edit, delete, and mark-complete actions.
 */
public class HomeFragment extends Fragment implements HabitAdapter.HabitActionListener {

    private static final int REQ_ADD_HABIT  = 1001;
    private static final int REQ_EDIT_HABIT = 1002;

    // ─── UI ───────────────────────────────────────────────────────────────────────
    private RecyclerView rvHabits;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvGreeting, tvDate, tvEmptyState, tvHabitCount;
    private Button btnAddHabit;

    // ─── Data ─────────────────────────────────────────────────────────────────────
    private HabitAdapter habitAdapter;
    private List<Habit> habitList = new ArrayList<>();
    private FirebaseHelper firebaseHelper;
    private String todayDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        firebaseHelper = FirebaseHelper.getInstance();
        todayDate      = DateUtils.getTodayDate();

        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        loadHabits();

        return view;
    }

    private void initViews(View view) {
        rvHabits      = view.findViewById(R.id.rvHabits);
        swipeRefresh  = view.findViewById(R.id.swipeRefresh);
        progressBar   = view.findViewById(R.id.progressBar);
        tvGreeting    = view.findViewById(R.id.tvGreeting);
        tvDate        = view.findViewById(R.id.tvDate);
        tvEmptyState  = view.findViewById(R.id.tvEmptyState);
        tvHabitCount  = view.findViewById(R.id.tvHabitCount);
        btnAddHabit   = view.findViewById(R.id.btnAddHabit);

        // Set greeting based on time of day
        int hour = DateUtils.getCurrentHour();
        String greeting = hour < 12 ? "Good Morning ☀️"
                        : hour < 17 ? "Good Afternoon 🌤️"
                        : "Good Evening 🌙";
        tvGreeting.setText(greeting);
        tvDate.setText(DateUtils.formatTimestamp(System.currentTimeMillis()));
    }

    private void setupRecyclerView() {
        habitAdapter = new HabitAdapter(requireContext(), habitList, this);
        rvHabits.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHabits.setAdapter(habitAdapter);
    }

    private void setupClickListeners() {
        btnAddHabit.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddHabitActivity.class);
            startActivityForResult(intent, REQ_ADD_HABIT);
        });

        swipeRefresh.setOnRefreshListener(this::loadHabits);
    }

    // ─── Data Loading ─────────────────────────────────────────────────────────────

    private void loadHabits() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getHabits(habits -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);

            // Check each habit for missed day before displaying
            for (Habit h : habits) {
                StreakCalculator.checkForMissedDay(h, todayDate);
                // Mark as completedToday if lastCompletedDate == today
                h.setCompletedToday(todayDate.equals(h.getLastCompletedDate()));
            }

            habitList.clear();
            habitList.addAll(habits);
            habitAdapter.setHabits(habitList);

            // Update counter and empty state
            int count = habitList.size();
            tvHabitCount.setText(count + (count == 1 ? " habit today" : " habits today"));
            tvEmptyState.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
            rvHabits.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
        },
        e -> {
            progressBar.setVisibility(View.GONE);
            swipeRefresh.setRefreshing(false);
            Toast.makeText(requireContext(), "Failed to load habits", Toast.LENGTH_SHORT).show();
        });
    }

    // ─── HabitActionListener callbacks ───────────────────────────────────────────

    @Override
    public void onHabitComplete(Habit habit, int position) {
        if (habit.isCompletedToday()) {
            Toast.makeText(requireContext(), "Already completed today! ✅", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calculate new streak
        StreakCalculator.markCompleted(habit, todayDate);

        // Update Firestore
        firebaseHelper.updateHabit(habit,
                () -> {
                    // Also add a log entry
                    HabitLog log = new HabitLog(
                            habit.getId(), todayDate, true, DateUtils.getCurrentHour());
                    firebaseHelper.addHabitLog(habit.getId(), log, () -> {}, e -> {});

                    habitAdapter.updateItem(position, habit);
                    Toast.makeText(requireContext(),
                            StreakCalculator.getStreakMotivation(habit.getCurrentStreak()),
                            Toast.LENGTH_SHORT).show();
                },
                e -> Toast.makeText(requireContext(), "Failed to update", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onHabitEdit(Habit habit, int position) {
        Intent intent = new Intent(requireContext(), EditHabitActivity.class);
        intent.putExtra(EditHabitActivity.EXTRA_HABIT_ID, habit.getId());
        intent.putExtra(EditHabitActivity.EXTRA_HABIT_NAME, habit.getName());
        intent.putExtra(EditHabitActivity.EXTRA_HABIT_DESC, habit.getDescription());
        intent.putExtra(EditHabitActivity.EXTRA_HABIT_CATEGORY, habit.getCategory());
        intent.putExtra(EditHabitActivity.EXTRA_REMINDER_TIME, habit.getReminderTime());
        intent.putExtra(EditHabitActivity.EXTRA_REMINDER_ON, habit.isReminderEnabled());
        startActivityForResult(intent, REQ_EDIT_HABIT);
    }

    @Override
    public void onHabitDelete(Habit habit, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Habit")
                .setMessage("Delete \"" + habit.getName() + "\"? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Cancel any active reminder
                    NotificationHelper.cancelReminder(
                            requireContext(), habit.getId().hashCode());

                    firebaseHelper.deleteHabit(habit.getId(),
                            () -> {
                                habitAdapter.removeItem(position);
                                Toast.makeText(requireContext(), "Habit deleted",
                                        Toast.LENGTH_SHORT).show();
                            },
                            e -> Toast.makeText(requireContext(), "Delete failed",
                                    Toast.LENGTH_SHORT).show()
                    );
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onHabitClick(Habit habit, int position) {
        Intent intent = new Intent(requireContext(), HabitDetailActivity.class);
        intent.putExtra(HabitDetailActivity.EXTRA_HABIT_ID, habit.getId());
        intent.putExtra(HabitDetailActivity.EXTRA_HABIT_NAME, habit.getName());
        startActivity(intent);
    }

    // ─── Activity results ─────────────────────────────────────────────────────────

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == android.app.Activity.RESULT_OK) {
            loadHabits(); // Refresh list after add/edit
        }
    }
}
