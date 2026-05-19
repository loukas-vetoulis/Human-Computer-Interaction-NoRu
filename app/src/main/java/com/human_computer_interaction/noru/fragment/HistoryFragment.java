package com.human_computer_interaction.noru.fragment;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.adapter.JournalEntryAdapter;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.mood.MoodBand;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Collections;
import java.util.List;

public class HistoryFragment extends Fragment {

    private LinearLayout moodRibbon;
    private TextView tvMoodLatestLabel;
    private TextView tvMoodLatestBlurb;
    private RecyclerView rvJournals;
    private TextView tvNoHistory;
    private TextView tvNoJournals;
    private MaterialCardView cardJournalLock;
    private TextInputEditText etJournalPin;
    private TextView tvJournalPinError;
    private MaterialButton btnJournalUnlock;

    private boolean journalUnlocked;
    private List<JournalEntry> cachedEntries;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        moodRibbon = view.findViewById(R.id.moodRibbon);
        tvMoodLatestLabel = view.findViewById(R.id.tvMoodLatestLabel);
        tvMoodLatestBlurb = view.findViewById(R.id.tvMoodLatestBlurb);
        rvJournals = view.findViewById(R.id.rvJournals);
        tvNoHistory = view.findViewById(R.id.tvNoHistory);
        tvNoJournals = view.findViewById(R.id.tvNoJournals);
        cardJournalLock = view.findViewById(R.id.cardJournalLock);
        etJournalPin = view.findViewById(R.id.etJournalPin);
        tvJournalPinError = view.findViewById(R.id.tvJournalPinError);
        btnJournalUnlock = view.findViewById(R.id.btnJournalUnlock);

        rvJournals.setLayoutManager(new LinearLayoutManager(requireContext()));
        journalUnlocked = false;

        btnJournalUnlock.setOnClickListener(v -> tryUnlock());
        etJournalPin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                tvJournalPinError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadData();
    }

    private void loadData() {
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        if (userId == PreferenceManager.NO_USER) return;
        DatabaseExecutor.run(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
            List<QuestionnaireSession> sessions = db.questionnaireDao().getRecentSessionsForUser(userId, 14);
            List<JournalEntry> entries = db.journalDao().getAllEntriesForUser(userId);
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                updateRibbon(sessions);
                cachedEntries = entries;
                updateJournals();
            });
        });
    }

    private void updateRibbon(List<QuestionnaireSession> sessions) {
        moodRibbon.removeAllViews();
        if (sessions == null || sessions.isEmpty()) {
            tvNoHistory.setVisibility(View.VISIBLE);
            moodRibbon.setVisibility(View.GONE);
            tvMoodLatestLabel.setVisibility(View.GONE);
            tvMoodLatestBlurb.setVisibility(View.GONE);
            return;
        }
        tvNoHistory.setVisibility(View.GONE);
        moodRibbon.setVisibility(View.VISIBLE);
        tvMoodLatestLabel.setVisibility(View.VISIBLE);
        tvMoodLatestBlurb.setVisibility(View.VISIBLE);

        Collections.reverse(sessions);
        float density = getResources().getDisplayMetrics().density;
        MoodBand latest = MoodBand.STEADY;
        for (int i = 0; i < sessions.size(); i++) {
            QuestionnaireSession s = sessions.get(i);
            MoodBand band = MoodBand.fromQuestionnaireScore(s.totalStressScore, 5);
            latest = band;

            View pill = new View(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.leftMargin = (int) (4 * density);
            pill.setLayoutParams(lp);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(12 * density);
            bg.setColor(ContextCompat.getColor(requireContext(), band.colorRes));
            pill.setBackground(bg);
            moodRibbon.addView(pill);
        }
        tvMoodLatestLabel.setText(latest.labelRes);
        tvMoodLatestBlurb.setText(latest.blurbRes);
    }

    private void updateJournals() {
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        JournalPrivacy privacy = new JournalPrivacy(new PreferenceManager(requireContext()));
        boolean savingEnabled = privacy.isSavingEnabled(userId);
        boolean hasPin = privacy.hasPin(userId);

        if (!savingEnabled) {
            cardJournalLock.setVisibility(View.GONE);
            rvJournals.setVisibility(View.GONE);
            tvNoJournals.setVisibility(View.VISIBLE);
            tvNoJournals.setText(R.string.journal_saving_off);
            return;
        }

        if (hasPin && !journalUnlocked) {
            cardJournalLock.setVisibility(View.VISIBLE);
            rvJournals.setVisibility(View.GONE);
            tvNoJournals.setVisibility(View.GONE);
            return;
        }

        cardJournalLock.setVisibility(View.GONE);
        if (cachedEntries == null || cachedEntries.isEmpty()) {
            tvNoJournals.setVisibility(View.VISIBLE);
            tvNoJournals.setText(R.string.no_journals_yet);
            rvJournals.setVisibility(View.GONE);
            return;
        }
        tvNoJournals.setVisibility(View.GONE);
        rvJournals.setVisibility(View.VISIBLE);
        rvJournals.setAdapter(new JournalEntryAdapter(cachedEntries));
    }

    private void tryUnlock() {
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        String pin = etJournalPin.getText() == null ? "" : etJournalPin.getText().toString().trim();
        if (pin.isEmpty()) return;
        JournalPrivacy privacy = new JournalPrivacy(new PreferenceManager(requireContext()));
        if (privacy.verifyPin(userId, pin)) {
            journalUnlocked = true;
            tvJournalPinError.setVisibility(View.GONE);
            etJournalPin.setText("");
            updateJournals();
        } else {
            tvJournalPinError.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }
}
