package com.habittracker.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.adapters.HabitAdapter;
import com.habittracker.app.models.Habit;
import com.habittracker.app.models.HabitLog;
import com.habittracker.app.utils.AIRecommendationEngine;
import com.habittracker.app.utils.FirebaseHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * AIRecommendationActivity — Loads all habits + their logs, runs the
 * AIRecommendationEngine, and displays personalised suggestions.
 */
public class AIRecommendationActivity extends AppCompatActivity {

    private RecyclerView rvRecommendations;
    private ProgressBar progressBar;
    private ImageButton btnBack;

    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_recommendation);

        firebaseHelper = FirebaseHelper.getInstance();

        rvRecommendations = findViewById(R.id.rvRecommendations);
        progressBar       = findViewById(R.id.progressBar);
        btnBack           = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        rvRecommendations.setLayoutManager(new LinearLayoutManager(this));

        loadRecommendations();
    }

    /**
     * Fetches all habits, then loads 30 recent logs for each, and finally
     * passes everything to the AI engine.
     */
    private void loadRecommendations() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseHelper.getHabits(habits -> {
            if (habits.isEmpty()) {
                progressBar.setVisibility(View.GONE);
                return;
            }

            Map<String, List<HabitLog>> logsMap = new HashMap<>();
            AtomicInteger remaining = new AtomicInteger(habits.size());

            for (Habit habit : habits) {
                firebaseHelper.getHabitLogs(habit.getId(), 30,
                        logs -> {
                            logsMap.put(habit.getId(), logs);
                            if (remaining.decrementAndGet() == 0) {
                                // All logs loaded — generate recommendations
                                List<AIRecommendationEngine.Recommendation> recs =
                                        AIRecommendationEngine.generateRecommendations(habits, logsMap);

                                progressBar.setVisibility(View.GONE);
                                displayRecommendations(recs);
                            }
                        },
                        e -> {
                            logsMap.put(habit.getId(), new ArrayList<>());
                            if (remaining.decrementAndGet() == 0) {
                                List<AIRecommendationEngine.Recommendation> recs =
                                        AIRecommendationEngine.generateRecommendations(habits, logsMap);
                                progressBar.setVisibility(View.GONE);
                                displayRecommendations(recs);
                            }
                        }
                );
            }
        }, e -> progressBar.setVisibility(View.GONE));
    }

    /**
     * Binds the recommendation list to the RecyclerView via an inline adapter.
     */
    private void displayRecommendations(List<AIRecommendationEngine.Recommendation> recs) {
        rvRecommendations.setAdapter(new RecommendationAdapter(recs));
    }

    // ─── Inner adapter ────────────────────────────────────────────────────────────

    private static class RecommendationAdapter
            extends RecyclerView.Adapter<RecommendationAdapter.VH> {

        private final List<AIRecommendationEngine.Recommendation> items;

        RecommendationAdapter(List<AIRecommendationEngine.Recommendation> items) {
            this.items = items;
        }

        @Override
        public VH onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View v = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_recommendation, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            AIRecommendationEngine.Recommendation rec = items.get(position);
            holder.tvEmoji.setText(rec.emoji);
            holder.tvTitle.setText(rec.title);
            holder.tvMessage.setText(rec.message);

            if (rec.actionLabel != null) {
                holder.btnAction.setVisibility(View.VISIBLE);
                holder.btnAction.setText(rec.actionLabel);
                holder.btnAction.setOnClickListener(v -> {
                    android.widget.Toast.makeText(v.getContext(),
                            "Action: " + rec.actionLabel, android.widget.Toast.LENGTH_SHORT).show();
                });
            } else {
                holder.btnAction.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            android.widget.TextView tvEmoji, tvTitle, tvMessage;
            android.widget.Button btnAction;

            VH(View v) {
                super(v);
                tvEmoji   = v.findViewById(R.id.tvRecEmoji);
                tvTitle   = v.findViewById(R.id.tvRecTitle);
                tvMessage = v.findViewById(R.id.tvRecMessage);
                btnAction = v.findViewById(R.id.btnRecAction);
            }
        }
    }
}
