package com.human_computer_interaction.noru.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.mood.MoodBand;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JournalEntryAdapter extends RecyclerView.Adapter<JournalEntryAdapter.EntryViewHolder> {

    public interface OnEntryAction {
        void onArchive(JournalEntry entry);
        void onRestore(JournalEntry entry);
    }

    public interface OnEntryClick {
        void onOpen(JournalEntry entry);
    }

    private final List<JournalEntry> entries;
    private final OnEntryAction actionListener;
    private OnEntryClick clickListener;
    private final boolean archivedList;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault());

    public JournalEntryAdapter(List<JournalEntry> entries) {
        this(entries, null, false);
    }

    public JournalEntryAdapter(List<JournalEntry> entries, OnEntryAction listener, boolean archivedList) {
        this.entries = entries;
        this.actionListener = listener;
        this.archivedList = archivedList;
    }

    public void setOnEntryClick(OnEntryClick listener) {
        this.clickListener = listener;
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

        MoodBand band = MoodBand.fromJournalLevel(entry.detectedStressLevel);
        holder.badge.setText(band.labelRes);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(100f);
        bg.setColor(ContextCompat.getColor(holder.itemView.getContext(), band.colorRes));
        holder.badge.setBackground(bg);

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onOpen(entry);
        });

        if (actionListener != null) {
            holder.itemView.setOnLongClickListener(v -> {
                PopupMenu menu = new PopupMenu(v.getContext(), v);
                if (archivedList) {
                    menu.getMenu().add(0, 1, 0, R.string.journal_action_restore);
                } else {
                    menu.getMenu().add(0, 2, 0, R.string.journal_action_archive);
                }
                menu.setOnMenuItemClickListener((MenuItem item) -> {
                    if (item.getItemId() == 1) actionListener.onRestore(entry);
                    else if (item.getItemId() == 2) actionListener.onArchive(entry);
                    return true;
                });
                menu.show();
                return true;
            });
        } else {
            holder.itemView.setOnLongClickListener(null);
        }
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
