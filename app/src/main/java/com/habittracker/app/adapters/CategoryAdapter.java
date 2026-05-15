package com.habittracker.app.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.habittracker.app.R;
import com.habittracker.app.models.Habit;

import java.util.List;

/**
 * Adapter for the horizontal category chip selector in AddHabitActivity / EditHabitActivity.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final Context context;
    private final List<String> categories;
    private int selectedPosition = 0;
    private OnCategorySelectedListener listener;

    public interface OnCategorySelectedListener {
        void onCategorySelected(String category);
    }

    public CategoryAdapter(Context context, List<String> categories,
                           OnCategorySelectedListener listener) {
        this.context    = context;
        this.categories = categories;
        this.listener   = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_category_chip, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        String category = categories.get(position);
        holder.bind(category, position == selectedPosition);

        holder.itemView.setOnClickListener(v -> {
            int prev = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(prev);
            notifyItemChanged(selectedPosition);
            if (listener != null) {
                listener.onCategorySelected(categories.get(selectedPosition));
            }
        });
    }

    @Override
    public int getItemCount() { return categories.size(); }

    /** Returns the currently selected category string */
    public String getSelectedCategory() {
        return categories.get(selectedPosition);
    }

    /** Pre-selects a category by value */
    public void setSelectedCategory(String category) {
        int idx = categories.indexOf(category);
        if (idx >= 0) {
            selectedPosition = idx;
            notifyDataSetChanged();
        }
    }

    // ─── ViewHolder ───────────────────────────────────────────────────────────────

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji;
        TextView tvName;
        View container;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji   = itemView.findViewById(R.id.tvChipEmoji);
            tvName    = itemView.findViewById(R.id.tvChipName);
            container = itemView.findViewById(R.id.chipContainer);
        }

        void bind(String category, boolean isSelected) {
            tvEmoji.setText(Habit.getCategoryEmoji(category));
            tvName.setText(category);

            if (isSelected) {
                int color = Habit.getCategoryColor(category);
                container.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(color));
                tvName.setTextColor(Color.WHITE);
            } else {
                container.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#F5F5F5")));
                tvName.setTextColor(Color.parseColor("#555555"));
            }
        }
    }
}
