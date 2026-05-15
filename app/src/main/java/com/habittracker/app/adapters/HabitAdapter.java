package com.habittracker.app.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.models.Habit;

import java.util.List;

/**
 * RecyclerView adapter for displaying the list of user habits.
 * Supports completion toggling, edit, and delete actions via callbacks.
 */
public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    // ─── Callback Interface ───────────────────────────────────────────────────────

    public interface HabitActionListener {
        void onHabitComplete(Habit habit, int position);
        void onHabitEdit(Habit habit, int position);
        void onHabitDelete(Habit habit, int position);
        void onHabitClick(Habit habit, int position);
    }

    // ─── Fields ───────────────────────────────────────────────────────────────────

    private final Context context;
    private List<Habit> habits;
    private final HabitActionListener listener;

    public HabitAdapter(Context context, List<Habit> habits, HabitActionListener listener) {
        this.context  = context;
        this.habits   = habits;
        this.listener = listener;
    }

    // ─── RecyclerView.Adapter overrides ──────────────────────────────────────────

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.bind(habit, position);
    }

    @Override
    public int getItemCount() { return habits.size(); }

    // ─── Data update helpers ──────────────────────────────────────────────────────

    /** Replaces the entire dataset and refreshes the list. */
    public void setHabits(List<Habit> newHabits) {
        this.habits = newHabits;
        notifyDataSetChanged();
    }

    /** Removes a single item and notifies. */
    public void removeItem(int position) {
        habits.remove(position);
        notifyItemRemoved(position);
    }

    /** Updates a single item in place. */
    public void updateItem(int position, Habit updatedHabit) {
        habits.set(position, updatedHabit);
        notifyItemChanged(position);
    }

    // ─── ViewHolder ───────────────────────────────────────────────────────────────

    class HabitViewHolder extends RecyclerView.ViewHolder {

        CardView cardView;
        View categoryAccent;
        TextView tvCategoryEmoji;
        TextView tvHabitName;
        TextView tvCategory;
        TextView tvStreak;
        TextView tvReminderTime;
        ImageButton btnComplete;
        ImageButton btnEdit;
        ImageButton btnDelete;

        HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView        = itemView.findViewById(R.id.cardHabit);
            categoryAccent  = itemView.findViewById(R.id.viewCategoryAccent);
            tvCategoryEmoji = itemView.findViewById(R.id.tvCategoryEmoji);
            tvHabitName     = itemView.findViewById(R.id.tvHabitName);
            tvCategory      = itemView.findViewById(R.id.tvCategory);
            tvStreak        = itemView.findViewById(R.id.tvStreak);
            tvReminderTime  = itemView.findViewById(R.id.tvReminderTime);
            btnComplete     = itemView.findViewById(R.id.btnComplete);
            btnEdit         = itemView.findViewById(R.id.btnEdit);
            btnDelete       = itemView.findViewById(R.id.btnDelete);
        }

        void bind(Habit habit, int position) {
            // ── Text ──────────────────────────────────────────────────────────────
            tvHabitName.setText(habit.getName());
            tvCategory.setText(habit.getCategory());
            tvCategoryEmoji.setText(Habit.getCategoryEmoji(habit.getCategory()));
            tvStreak.setText("🔥 " + habit.getCurrentStreak() + " day streak");

            if (habit.isReminderEnabled() && habit.getReminderTime() != null) {
                tvReminderTime.setVisibility(View.VISIBLE);
                tvReminderTime.setText("⏰ " +
                        com.habittracker.app.utils.DateUtils.formatTimeForDisplay(habit.getReminderTime()));
            } else {
                tvReminderTime.setVisibility(View.GONE);
            }

            // ── Category color accent ─────────────────────────────────────────────
            int color = Habit.getCategoryColor(habit.getCategory());
            categoryAccent.setBackgroundColor(color);

            // ── Completion state ──────────────────────────────────────────────────
            if (habit.isCompletedToday()) {
                btnComplete.setImageResource(R.drawable.ic_check_circle);
                btnComplete.setColorFilter(Color.parseColor("#4CAF50"));
                cardView.setCardElevation(2f);
                cardView.setAlpha(0.8f);
            } else {
                btnComplete.setImageResource(R.drawable.ic_circle_outline);
                btnComplete.clearColorFilter();
                cardView.setCardElevation(8f);
                cardView.setAlpha(1.0f);
            }

            // ── Click listeners ───────────────────────────────────────────────────
            btnComplete.setOnClickListener(v -> listener.onHabitComplete(habit, position));
            btnEdit.setOnClickListener(v -> listener.onHabitEdit(habit, position));
            btnDelete.setOnClickListener(v -> listener.onHabitDelete(habit, position));
            itemView.setOnClickListener(v -> listener.onHabitClick(habit, position));
        }
    }
}
