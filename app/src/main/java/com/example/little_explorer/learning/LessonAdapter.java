
package com.example.little_explorer.learning;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.little_explorer.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    public interface OnLessonClickListener {
        void onLessonClick(LessonItem item);
    }

    private final List<LessonItem> items;
    private final OnLessonClickListener listener;

    public LessonAdapter(List<LessonItem> items, OnLessonClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);

        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        LessonItem item = items.get(position);

        holder.textLabel.setText(item.getLabel());

        holder.textLabel.setTextSize(
                LessonItem.ANIMAL.equals(item.getCategory()) ? 22 : 44
        );

        holder.card.setCardBackgroundColor(
                ContextCompat.getColor(
                        holder.itemView.getContext(),
                        getCategoryColor(item.getCategory())
                )
        );

        holder.card.setOnClickListener(v -> listener.onLessonClick(item));
    }

    private int getCategoryColor(String category) {
        if (LessonItem.NUMBER.equals(category)) {
            return R.color.number_color;
        } else if (LessonItem.ANIMAL.equals(category)) {
            return R.color.animal_color;
        } else if (LessonItem.COLOUR.equals(category)) {
            return R.color.colour_color;
        } else if (LessonItem.SHAPE.equals(category)) {
            return R.color.shape_color;
        } else {
            return R.color.alphabet_color;
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {

        final MaterialCardView card;
        final TextView textLabel;

        LessonViewHolder(@NonNull View itemView) {
            super(itemView);

            card = (MaterialCardView) itemView;
            textLabel = itemView.findViewById(R.id.textLabel);
        }
    }
}
