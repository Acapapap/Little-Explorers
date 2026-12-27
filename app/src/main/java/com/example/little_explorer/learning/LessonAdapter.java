package com.example.little_explorer.learning;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.little_explorer.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class LessonAdapter extends
        RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(LessonItem item);
    }

    private final List<LessonItem> items;
    private final OnLessonClickListener listener;

    public LessonAdapter(
            List<LessonItem> items,
            OnLessonClickListener listener) {

        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);

        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull LessonViewHolder holder,
            int position) {

        LessonItem item = items.get(position);

        holder.textLabel.setText(item.getLabel());

        // Apply original category colour with raised design.

        holder.textLabel.setBackgroundResource(
                getCategoryBackground(item.getCategory())
        );

        // Maintain text spacing above the raised shadow.

        int horizontalPadding = Math.round(
                4 * holder.itemView.getResources()
                        .getDisplayMetrics().density
        );

        int bottomPadding = Math.round(
                6 * holder.itemView.getResources()
                        .getDisplayMetrics().density
        );

        holder.textLabel.setPadding(
                horizontalPadding,
                0,
                horizontalPadding,
                bottomPadding
        );

        // Open selected lesson.

        holder.card.setOnClickListener(v ->
                listener.onLessonClick(item));
    }

    private int getCategoryBackground(String category) {

        if (LessonItem.NUMBER.equals(category)) {

            return R.drawable.explorer_lesson_number;

        } else {

            return R.drawable.explorer_lesson_alphabet;
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LessonViewHolder
            extends RecyclerView.ViewHolder {

        final MaterialCardView card;
        final TextView textLabel;

        LessonViewHolder(@NonNull View itemView) {

            super(itemView);

            card = (MaterialCardView) itemView;

            textLabel = itemView.findViewById(
                    R.id.textLabel
            );
        }
    }
}
