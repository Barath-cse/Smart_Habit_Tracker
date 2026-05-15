package com.habittracker.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.activities.AIRecommendationActivity;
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
 * AIFragment — Preview of top 3 AI recommendations with a "View All" button
 * that opens the full AIRecommendationActivity.
 */
public class AIFragment extends Fragment {

    private RecyclerView rvPreview;
    private ProgressBar progressBar;
    private Button btnViewAll;

    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        rvPreview   = view.findViewById(R.id.rvAIPreview);
        progressBar = view.findViewById(R.id.progressBar);
        btnViewAll  = view.findViewById(R.id.btnViewAllRecommendations);

        rvPreview.setLayoutManager(new LinearLayoutManager(requireContext()));

        btnViewAll.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AIRecommendationActivity.class)));

        loadPreviewRecommendations();
        return view;
    }

    private void loadPreviewRecommendations() {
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
                                buildAndShowPreview(habits, logsMap);
                            }
                        },
                        e -> {
                            logsMap.put(habit.getId(), new ArrayList<>());
                            if (remaining.decrementAndGet() == 0) {
                                buildAndShowPreview(habits, logsMap);
                            }
                        }
                );
            }
        }, e -> progressBar.setVisibility(View.GONE));
    }

    private void buildAndShowPreview(List<Habit> habits,
                                     Map<String, List<HabitLog>> logsMap) {
        progressBar.setVisibility(View.GONE);

        List<AIRecommendationEngine.Recommendation> allRecs =
                AIRecommendationEngine.generateRecommendations(habits, logsMap);

        // Show only top 3 in the fragment preview
        List<AIRecommendationEngine.Recommendation> preview =
                allRecs.subList(0, Math.min(3, allRecs.size()));

        rvPreview.setAdapter(new AIPreviewAdapter(preview));
    }

    // ─── Inner Adapter ────────────────────────────────────────────────────────────

    private static class AIPreviewAdapter
            extends RecyclerView.Adapter<AIPreviewAdapter.VH> {

        private final List<AIRecommendationEngine.Recommendation> items;

        AIPreviewAdapter(List<AIRecommendationEngine.Recommendation> items) {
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
