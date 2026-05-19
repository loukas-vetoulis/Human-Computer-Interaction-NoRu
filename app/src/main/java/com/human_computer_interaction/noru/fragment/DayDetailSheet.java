package com.human_computer_interaction.noru.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.JournalDetailActivity;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.DailySuggestion;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.mood.MoodBand;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DayDetailSheet extends BottomSheetDialogFragment {

    private static final String ARG_DATE_KEY = "date_key";
    private static final String ARG_DATE_LABEL = "date_label";
    private static final String ARG_DAY_START = "day_start";
    private static final String ARG_DAY_END = "day_end";
    private static final String ARG_MOOD = "mood_ordinal";

    public static DayDetailSheet create(String dateKey, String dateLabel,
                                        long dayStart, long dayEnd, MoodBand mood) {
        DayDetailSheet sheet = new DayDetailSheet();
        Bundle args = new Bundle();
        args.putString(ARG_DATE_KEY, dateKey);
        args.putString(ARG_DATE_LABEL, dateLabel);
        args.putLong(ARG_DAY_START, dayStart);
        args.putLong(ARG_DAY_END, dayEnd);
        args.putInt(ARG_MOOD, mood == null ? -1 : mood.ordinal());
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_day_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = requireArguments();
        String dateKey = args.getString(ARG_DATE_KEY);
        String dateLabel = args.getString(ARG_DATE_LABEL);
        long dayStart = args.getLong(ARG_DAY_START);
        long dayEnd = args.getLong(ARG_DAY_END);
        int moodOrdinal = args.getInt(ARG_MOOD, -1);

        TextView tvDayLabel = view.findViewById(R.id.tvDayLabel);
        TextView tvDayMood = view.findViewById(R.id.tvDayMood);
        TextView tvDayBlurb = view.findViewById(R.id.tvDayBlurb);
        TextView tvSuggestion = view.findViewById(R.id.tvSuggestion);
        TextView tvSuggestionLabel = view.findViewById(R.id.tvSuggestionLabel);
        TextView tvJournalLabel = view.findViewById(R.id.tvJournalLabel);
        TextView tvJournalExcerpt = view.findViewById(R.id.tvJournalExcerpt);
        MaterialButton btnReadFull = view.findViewById(R.id.btnReadFull);

        tvDayLabel.setText(dateLabel);

        if (moodOrdinal >= 0) {
            MoodBand band = MoodBand.values()[moodOrdinal];
            tvDayMood.setVisibility(View.VISIBLE);
            tvDayMood.setText(band.labelRes);
            tvDayBlurb.setVisibility(View.VISIBLE);
            tvDayBlurb.setText(band.blurbRes);
        } else {
            tvDayMood.setVisibility(View.GONE);
            tvDayBlurb.setVisibility(View.GONE);
        }

        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        DatabaseExecutor.run(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
            DailySuggestion suggestion = db.dailySuggestionDao().getForDay(userId, dateKey);
            List<JournalEntry> entries = db.journalDao().getActiveEntriesForUser(userId);
            JournalEntry journalForDay = null;
            for (JournalEntry e : entries) {
                if (e.timestamp >= dayStart && e.timestamp < dayEnd) {
                    journalForDay = e;
                    break;
                }
            }
            final JournalEntry finalJournal = journalForDay;
            DatabaseExecutor.runOnMainThread(() -> {
                if (suggestion != null) {
                    tvSuggestionLabel.setVisibility(View.VISIBLE);
                    tvSuggestion.setVisibility(View.VISIBLE);
                    PracticeData practice = PracticeData.getById(suggestion.practiceId);
                    String practiceName = getString(practice.nameRes);
                    String reason = "";
                    if (suggestion.reasonResName != null) {
                        int resId = getResources().getIdentifier(
                                suggestion.reasonResName, "string",
                                requireContext().getPackageName());
                        if (resId != 0) reason = getString(resId);
                    }
                    tvSuggestion.setText(getString(R.string.day_detail_suggestion_format,
                            practiceName, reason));
                } else {
                    tvSuggestionLabel.setVisibility(View.GONE);
                    tvSuggestion.setVisibility(View.GONE);
                }

                if (finalJournal != null) {
                    tvJournalLabel.setVisibility(View.VISIBLE);
                    tvJournalExcerpt.setVisibility(View.VISIBLE);
                    String text = finalJournal.text == null ? "" : finalJournal.text;
                    if (text.length() > 200) text = text.substring(0, 200) + "…";
                    tvJournalExcerpt.setText(text);
                    btnReadFull.setVisibility(View.VISIBLE);
                    final long id = finalJournal.id;
                    btnReadFull.setOnClickListener(v -> {
                        Intent intent = new Intent(requireContext(), JournalDetailActivity.class);
                        intent.putExtra(JournalDetailActivity.EXTRA_JOURNAL_ID, id);
                        startActivity(intent);
                        dismiss();
                    });
                } else {
                    tvJournalLabel.setVisibility(View.GONE);
                    tvJournalExcerpt.setVisibility(View.GONE);
                    btnReadFull.setVisibility(View.GONE);
                }
            });
        });
    }
}
