package com.habittracker.app.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.habittracker.app.R;
import com.habittracker.app.models.Habit;
import com.habittracker.app.utils.DateUtils;
import com.habittracker.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * AnalyticsFragment — Shows weekly bar chart, category pie chart,
 * and a monthly streak line chart.
 */
public class AnalyticsFragment extends Fragment {

    // ─── Views ────────────────────────────────────────────────────────────────────
    private BarChart barChart;
    private PieChart pieChart;
    private LineChart lineChart;
    private ProgressBar progressBar;
    private TextView tvTotalHabits, tvCompletionRate, tvSuccessRate, tvAvgStreak;

    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        initViews(view);
        loadAnalytics();

        return view;
    }

    private void initViews(View view) {
        barChart         = view.findViewById(R.id.barChart);
        pieChart         = view.findViewById(R.id.pieChart);
        lineChart        = view.findViewById(R.id.lineChart);
        progressBar      = view.findViewById(R.id.progressBar);
        tvTotalHabits    = view.findViewById(R.id.tvTotalHabits);
        tvCompletionRate = view.findViewById(R.id.tvCompletionRate);
        tvSuccessRate    = view.findViewById(R.id.tvSuccessRate);
        tvAvgStreak      = view.findViewById(R.id.tvAvgStreak);
    }

    /** Loads habits from Firestore and builds all charts. */
    private void loadAnalytics() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getHabits(habits -> {
            progressBar.setVisibility(View.GONE);

            if (habits.isEmpty()) return;

            updateSummaryStats(habits);
            setupWeeklyBarChart(habits);
            setupCategoryPieChart(habits);
            setupStreakLineChart(habits);
        }, e -> progressBar.setVisibility(View.GONE));
    }

    // ─── Summary Stats ────────────────────────────────────────────────────────────

    private void updateSummaryStats(List<Habit> habits) {
        String today = DateUtils.getTodayDate();
        int total     = habits.size();
        int completed = 0;
        int totalCompletions = 0;
        int totalStreaks = 0;

        for (Habit h : habits) {
            if (today.equals(h.getLastCompletedDate())) completed++;
            totalCompletions += h.getTotalCompletions();
            totalStreaks += h.getCurrentStreak();
        }

        int completionPct = total > 0 ? (completed * 100 / total) : 0;
        float avgStreak   = total > 0 ? (float) totalStreaks / total : 0f;

        tvTotalHabits.setText(String.valueOf(total));
        tvCompletionRate.setText(completed + "/" + total);
        tvSuccessRate.setText(completionPct + "%");
        tvAvgStreak.setText(String.format("%.1f days", avgStreak));
    }

    // ─── Weekly Bar Chart ─────────────────────────────────────────────────────────

    /**
     * Bar chart: for each of the last 7 days, shows how many habits were completed.
     * Since we compute from lastCompletedDate on the habit objects (not logs),
     * this shows today's completion as day 7.
     */
    private void setupWeeklyBarChart(List<Habit> habits) {
        String[] last7 = DateUtils.getLast7DayDates();
        List<BarEntry> entries = new ArrayList<>();
        String[] dayLabels = new String[7];

        for (int i = 0; i < 7; i++) {
            String date = last7[i];
            int count = 0;
            for (Habit h : habits) {
                if (date.equals(h.getLastCompletedDate())) count++;
            }
            entries.add(new BarEntry(i, count));
            dayLabels[i] = DateUtils.getDayLabel(6 - i);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Completions");
        dataSet.setColors(
                Color.parseColor("#6C63FF"), Color.parseColor("#5A55D2"),
                Color.parseColor("#8B7CF7"), Color.parseColor("#6C63FF"),
                Color.parseColor("#5A55D2"), Color.parseColor("#8B7CF7"),
                Color.parseColor("#6C63FF")
        );
        dataSet.setValueTextColor(Color.parseColor("#333333"));
        dataSet.setValueTextSize(10f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);

        styleBarChart(barChart, data, dayLabels);
    }

    private void styleBarChart(BarChart chart, BarData data, String[] labels) {
        chart.setData(data);
        chart.getDescription().setEnabled(false);
        chart.setFitBars(true);
        chart.setDrawGridBackground(false);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setExtraBottomOffset(10f);

        XAxis xAxis = chart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);

        chart.animateY(1000);
        chart.invalidate();
    }

    // ─── Category Pie Chart ───────────────────────────────────────────────────────

    private void setupCategoryPieChart(List<Habit> habits) {
        java.util.Map<String, Integer> categoryCount = new java.util.HashMap<>();
        for (Habit h : habits) {
            String cat = h.getCategory();
            categoryCount.put(cat, categoryCount.getOrDefault(cat, 0) + 1);
        }

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors  = new ArrayList<>();

        for (java.util.Map.Entry<String, Integer> entry : categoryCount.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            colors.add(Habit.getCategoryColor(entry.getKey()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Categories");
        dataSet.setColors(colors);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(8f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));

        pieChart.setData(data);
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setCenterText("Habits\nby Category");
        pieChart.setCenterTextSize(12f);
        pieChart.setCenterTextColor(Color.parseColor("#333333"));
        pieChart.animateY(1200, Easing.EaseInOutQuad);
        pieChart.invalidate();
    }

    // ─── Monthly Streak Line Chart ────────────────────────────────────────────────

    /**
     * Line chart: plots the current streak value for each habit as a point,
     * showing overall streak trends across all habits.
     */
    private void setupStreakLineChart(List<Habit> habits) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < habits.size(); i++) {
            entries.add(new Entry(i, habits.get(i).getCurrentStreak()));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Current Streaks");
        dataSet.setColor(Color.parseColor("#FF6B6B"));
        dataSet.setCircleColor(Color.parseColor("#FF6B6B"));
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#FFCDD2"));
        dataSet.setFillAlpha(80);
        dataSet.setValueTextSize(10f);
        dataSet.setValueTextColor(Color.parseColor("#333333"));
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(dataSet);

        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.getAxisLeft().setAxisMinimum(0f);
        lineChart.getXAxis().setDrawGridLines(false);
        lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        lineChart.setDrawGridBackground(false);
        lineChart.getLegend().setEnabled(false);
        lineChart.animateXY(1200, 800);
        lineChart.invalidate();
    }
}
