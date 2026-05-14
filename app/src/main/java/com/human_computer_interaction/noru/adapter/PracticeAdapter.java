package com.human_computer_interaction.noru.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.model.PracticeData;

import java.util.List;

public class PracticeAdapter extends RecyclerView.Adapter<PracticeAdapter.PracticeViewHolder> {

    public interface OnPracticeClickListener {
        void onPracticeClick(PracticeData practice);
    }

    private final List<PracticeData> practices;
    private final OnPracticeClickListener listener;

    public PracticeAdapter(List<PracticeData> practices, OnPracticeClickListener listener) {
        this.practices = practices;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PracticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_practice_card, parent, false);
        return new PracticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PracticeViewHolder holder, int position) {
        PracticeData practice = practices.get(position);
        holder.icon.setImageResource(practice.iconRes);
        holder.name.setText(practice.nameRes);
        holder.duration.setText(holder.itemView.getContext()
                .getString(R.string.min_format, practice.durationMinutes));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPracticeClick(practice);
        });
    }

    @Override
    public int getItemCount() {
        return practices.size();
    }

    static class PracticeViewHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView duration;

        PracticeViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.ivPracticeIcon);
            name = itemView.findViewById(R.id.tvPracticeName);
            duration = itemView.findViewById(R.id.tvPracticeDuration);
        }
    }
}
