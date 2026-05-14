package com.human_computer_interaction.noru.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.util.StressAnalyzer;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JournalEntryAdapter extends RecyclerView.Adapter<JournalEntryAdapter.EntryViewHolder> {

    private final List<JournalEntry> entries;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault());

    public JournalEntryAdapter(List<JournalEntry> entries) {
        this.entries = entries;
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_journal_entry, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        JournalEntry entry = entries.get(position);
        holder.date.setText(dateFormat.format(new Date(entry.timestamp)));
        holder.text.setText(entry.text);

        int colorRes;
        int labelRes;
        switch (entry.detectedStressLevel) {
            case StressAnalyzer.LEVEL_HIGH:
                colorRes = R.color.stress_high;
                labelRes = R.string.stress_level_high;
                break;
            case StressAnalyzer.LEVEL_MEDIUM:
                colorRes = R.color.stress_medium;
                labelRes = R.string.stress_level_medium;
                break;
            default:
                colorRes = R.color.stress_low;
                labelRes = R.string.stress_level_low;
                break;
        }
        holder.badge.setText(labelRes);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(100f);
        bg.setColor(ContextCompat.getColor(holder.itemView.getContext(), colorRes));
        holder.badge.setBackground(bg);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        final TextView date;
        final TextView text;
        final TextView badge;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.tvJournalDate);
            text = itemView.findViewById(R.id.tvJournalText);
            badge = itemView.findViewById(R.id.tvStressBadge);
        }
    }
}
