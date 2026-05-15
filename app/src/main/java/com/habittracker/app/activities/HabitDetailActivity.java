package com.habittracker.app.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.habittracker.app.R;
import com.habittracker.app.models.Habit;
import com.habittracker.app.models.HabitLog;
import com.habittracker.app.utils.DateUtils;
import com.habittracker.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HabitDetailActivity — Shows streak stats and a 7-day completion bar chart
 * for a single habit.
 */
public class HabitDetailActivity extends AppCompatActivity {

    public static final String EXTRA_HABIT_ID   = "habit_id";
    public static final String EXTRA_HABIT_NAME = "habit_name";

    private TextView tvHabitName, tvCurrentStreak, tvLongestStreak,
            tvTotalCompletions, tvStreakMessage, tvCategory;
    private BarChart barChart;
    private ProgressBar progressBar;
    private ImageButton btnBack, btnEdit;

    private String habitId, habitName;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_habit_detail);

        firebaseHelper = FirebaseHelper.getInstance();

        habitId   = getIntent().getStringExtra(EXTRA_HABIT_ID);
        habitName = getIntent().getStringExtra(EXTRA_HABIT_NAME);

        initViews();
        loadHabitDetail();
    }

    private void initViews() {
        tvHabitName        = findViewById(R.id.tvHabitName);
        tvCurrentStreak    = findViewById(R.id.tvCurrentStreak);
        tvLongestStreak    = findViewById(R.id.tvLongestStreak);
        tvTotalCompletions = findViewById(R.id.tvTotalCompletions);
        tvStreakMessage    = findViewById(R.id.tvStreakMessage);
        tvCategory         = findViewById(R.id.tvCategory);
        barChart           = findViewById(R.id.barChart);
        progressBar        = findViewById(R.id.progressBar);
        btnBack            = findViewById(R.id.btnBack);
        btnEdit            = findViewById(R.id.btnEdit);

        tvHabitName.setText(habitName);
        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> {
            // Edit is handled in HomeFragment; pass result back
            setResult(RESULT_FIRST_USER);
            finish();
        });
    }

    /** Loads habit details and recent logs from Firestore in parallel. */
    private void loadHabitDetail() {
        progressBar.setVisibility(View.VISIBLE);

        // Load all habits to find this one
        firebaseHelper.getHabits(habits -> {
            Habit found = null;
            for (Habit h : habits) {
                if (h.getId() != null && h.getId().equals(habitId)) {
                    found = h;
                    break;
                }
            }

            if (found == null) {
                progressBar.setVisibility(View.GONE);
                return;
            }

            final Habit habit = found;

            // ── Update stats UI ───────────────────────────────────────────────────
            tvCurrentStreak.setText(String.valueOf(habit.getCurrentStreak()));
            tvLongestStreak.setText(String.valueOf(habit.getLongestStreak()));
            tvTotalCompletions.setText(String.valueOf(habit.getTotalCompletions()));
            tvCategory.setText(Habit.getCategoryEmoji(habit.getCategory()) + " " + habit.getCategory());
            tvStreakMessage.setText(
                    com.habittracker.app.utils.StreakCalculator.getStreakMotivation(habit.getCurrentStreak()));

            // ── Load logs for chart ───────────────────────────────────────────────
            firebaseHelper.getHabitLogs(habitId, 30,
                    logs -> {
                        progressBar.setVisibility(View.GONE);
                        setupBarChart(logs);
                    },
                    e -> progressBar.setVisibility(View.GONE)
            );
        }, e -> progressBar.setVisibility(View.GONE));
    }

    /**
     * Renders a bar chart showing completion (1) vs missed (0) for the last 7 days.
     */
    private void setupBarChart(List<HabitLog> logs) {
        // Build a map: date → completed
        Map<String, Boolean> logMap = new HashMap<>();
        for (HabitLog log : logs) {
            logMap.put(log.getDate(), log.isCompleted());
        }

        String[] last7 = DateUtils.getLast7DayDates();
        List<BarEntry> entries = new ArrayList<>();
        String[] labels = new String[7];

        for (int i = 0; i < 7; i++) {
            boolean done = Boolean.TRUE.equals(logMap.get(last7[i]));
            entries.add(new BarEntry(i, done ? 1f : 0f));
            labels[i] = DateUtils.getDayLabel(6 - i);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Completion");
        dataSet.setColor(Color.parseColor("#6C63FF"));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);

        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.setFitBars(true);
        barChart.setDrawGridBackground(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setAxisMaximum(1.2f);
        barChart.getAxisRight().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setExtraBottomOffset(10f);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        barChart.animateY(800);
        barChart.invalidate();
    }
}
