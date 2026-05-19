package com.human_computer_interaction.noru.fragment;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.JournalDetailActivity;
import com.human_computer_interaction.noru.JournalsViewerActivity;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.adapter.JournalEntryAdapter;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.dao.JournalDao;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.mood.MoodBand;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.privacy.JournalUnlockSession;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HistoryFragment extends Fragment {

    private TextView tvMonthLabel;
    private GridLayout calendarGrid;
    private LinearLayout weekdaysRow;
    private RecyclerView rvJournals;
    private TextView tvNoHistory;
    private TextView tvNoJournals;
    private MaterialCardView cardJournalLock;
    private TextInputEditText etJournalPin;
    private TextView tvJournalPinError;
    private MaterialButton btnJournalUnlock;
    private TextView tvSeeAllJournals;

    private Calendar viewedMonth;
    private boolean journalUnlocked;
    private List<JournalEntry> cachedEntries;
    private Map<String, MoodBand> moodByDate = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvMonthLabel = view.findViewById(R.id.tvMonthLabel);
        calendarGrid = view.findViewById(R.id.calendarGrid);
        weekdaysRow = view.findViewById(R.id.weekdaysRow);
        rvJournals = view.findViewById(R.id.rvJournals);
        tvNoHistory = view.findViewById(R.id.tvNoHistory);
        tvNoJournals = view.findViewById(R.id.tvNoJournals);
        cardJournalLock = view.findViewById(R.id.cardJournalLock);
        etJournalPin = view.findViewById(R.id.etJournalPin);
        tvJournalPinError = view.findViewById(R.id.tvJournalPinError);
        btnJournalUnlock = view.findViewById(R.id.btnJournalUnlock);
        tvSeeAllJournals = view.findViewById(R.id.tvSeeAllJournals);
        ImageButton btnPrev = view.findViewById(R.id.btnPrevMonth);
        ImageButton btnNext = view.findViewById(R.id.btnNextMonth);

        rvJournals.setLayoutManager(new LinearLayoutManager(requireContext()));
        viewedMonth = Calendar.getInstance();
        viewedMonth.set(Calendar.DAY_OF_MONTH, 1);

        btnPrev.setOnClickListener(v -> { viewedMonth.add(Calendar.MONTH, -1); renderCalendar(); });
        btnNext.setOnClickListener(v -> { viewedMonth.add(Calendar.MONTH, 1); renderCalendar(); });

        tvSeeAllJournals.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), JournalsViewerActivity.class)));

        btnJournalUnlock.setOnClickListener(v -> tryUnlock());
        etJournalPin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                tvJournalPinError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        buildWeekdayHeader();
        loadData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void buildWeekdayHeader() {
        weekdaysRow.removeAllViews();
        String[] labels = {"M", "T", "W", "T", "F", "S", "S"};
        for (String l : labels) {
            TextView tv = new TextView(requireContext());
            tv.setText(l);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.noru_muted));
            tv.setTextSize(11f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(lp);
            weekdaysRow.addView(tv);
        }
    }

    private void loadData() {
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        if (userId == PreferenceManager.NO_USER) return;
        DatabaseExecutor.run(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
            List<QuestionnaireSession> sessions = db.questionnaireDao().getRecentSessionsForUser(userId, 90);
            List<JournalEntry> entries = db.journalDao().getActiveEntriesForUser(userId);
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                rebuildMoodMap(sessions);
                renderCalendar();
                cachedEntries = entries;
                updateJournals();
            });
        });
    }

    private void rebuildMoodMap(List<QuestionnaireSession> sessions) {
        moodByDate.clear();
        if (sessions == null) return;
        for (QuestionnaireSession s : sessions) {
            String key = DateKey.forTimestamp(s.timestamp);
            moodByDate.put(key, MoodBand.fromQuestionnaireScore(s.totalStressScore, 5));
        }
    }

    private void renderCalendar() {
        SimpleDateFormat monthFmt = new SimpleDateFormat("LLLL yyyy", Locale.getDefault());
        tvMonthLabel.setText(monthFmt.format(viewedMonth.getTime()));
        calendarGrid.removeAllViews();

        Calendar c = (Calendar) viewedMonth.clone();
        c.set(Calendar.DAY_OF_MONTH, 1);
        int firstDow = c.get(Calendar.DAY_OF_WEEK); // Sun=1..Sat=7
        int blanks = (firstDow - Calendar.MONDAY + 7) % 7;
        int daysInMonth = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        float density = getResources().getDisplayMetrics().density;

        SimpleDateFormat keyFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat labelFmt = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault());
        String todayKey = DateKey.today();

        for (int i = 0; i < blanks; i++) {
            calendarGrid.addView(emptySpacer(density));
        }
        for (int day = 1; day <= daysInMonth; day++) {
            Calendar dayCal = (Calendar) c.clone();
            dayCal.set(Calendar.DAY_OF_MONTH, day);
            String key = keyFmt.format(dayCal.getTime());
            MoodBand band = moodByDate.get(key);
            calendarGrid.addView(buildDayCell(day, key, band, todayKey, labelFmt, dayCal, density));
        }
    }

    private View emptySpacer(float density) {
        View v = new View(requireContext());
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = (int) (48 * density);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins((int) (3 * density), (int) (3 * density),
                (int) (3 * density), (int) (3 * density));
        v.setLayoutParams(lp);
        return v;
    }

    private View buildDayCell(int day, String dateKey, MoodBand band, String todayKey,
                              SimpleDateFormat labelFmt, Calendar dayCal, float density) {
        TextView cell = new TextView(requireContext());
        cell.setText(String.valueOf(day));
        cell.setGravity(Gravity.CENTER);
        cell.setTextSize(13f);
        cell.setTypeface(null, android.graphics.Typeface.BOLD);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(10 * density);
        boolean today = dateKey.equals(todayKey);
        if (band != null) {
            bg.setColor(ContextCompat.getColor(requireContext(), band.colorRes));
            boolean useWhiteText = band == MoodBand.STORMY || band == MoodBand.STRETCHED;
            cell.setTextColor(ContextCompat.getColor(requireContext(),
                    useWhiteText ? R.color.white : R.color.noru_ink));
        } else {
            bg.setColor(0x00000000);
            cell.setTextColor(ContextCompat.getColor(requireContext(),
                    today ? R.color.noru_ink : R.color.noru_muted));
            cell.setTypeface(null, android.graphics.Typeface.NORMAL);
            cell.setAlpha(today ? 1f : 0.5f);
        }
        if (today) {
            bg.setStroke((int) (2 * density),
                    ContextCompat.getColor(requireContext(), R.color.noru_green_900));
        }
        cell.setBackground(bg);

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = (int) (48 * density);
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.setMargins((int) (3 * density), (int) (3 * density),
                (int) (3 * density), (int) (3 * density));
        cell.setLayoutParams(lp);

        long start = startOfDay(dayCal);
        long end = start + 24L * 60L * 60L * 1000L;
        cell.setOnClickListener(v -> openDayDetail(dateKey, labelFmt.format(dayCal.getTime()),
                start, end, band));
        return cell;
    }

    private long startOfDay(Calendar dayCal) {
        Calendar c = (Calendar) dayCal.clone();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private void openDayDetail(String dateKey, String label, long dayStart, long dayEnd, MoodBand band) {
        DayDetailSheet sheet = DayDetailSheet.create(dateKey, label, dayStart, dayEnd, band);
        sheet.show(getParentFragmentManager(), "DayDetailSheet");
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

        if (hasPin && !journalUnlocked && !JournalUnlockSession.isUnlocked(userId)) {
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

        List<JournalEntry> top = cachedEntries.size() > 5
                ? new ArrayList<>(cachedEntries.subList(0, 5)) : cachedEntries;
        JournalEntryAdapter adapter = new JournalEntryAdapter(top,
                new JournalEntryAdapter.OnEntryAction() {
                    @Override public void onArchive(JournalEntry entry) { archiveEntry(entry, true); }
                    @Override public void onRestore(JournalEntry entry) { archiveEntry(entry, false); }
                }, false);
        adapter.setOnEntryClick(entry -> {
            Intent intent = new Intent(requireContext(), JournalDetailActivity.class);
            intent.putExtra(JournalDetailActivity.EXTRA_JOURNAL_ID, entry.id);
            startActivity(intent);
        });
        rvJournals.setAdapter(adapter);
    }

    private void tryUnlock() {
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        String pin = etJournalPin.getText() == null ? "" : etJournalPin.getText().toString().trim();
        if (pin.isEmpty()) return;
        JournalPrivacy privacy = new JournalPrivacy(new PreferenceManager(requireContext()));
        if (privacy.verifyPin(userId, pin)) {
            journalUnlocked = true;
            JournalUnlockSession.unlock(userId);
            etJournalPin.setText("");
            tvJournalPinError.setVisibility(View.GONE);
            updateJournals();
        } else {
            tvJournalPinError.setVisibility(View.VISIBLE);
        }
    }

    private void archiveEntry(JournalEntry entry, boolean archive) {
        DatabaseExecutor.run(() -> {
            JournalDao dao = AppDatabase.getInstance(requireContext().getApplicationContext()).journalDao();
            dao.setArchived(entry.id, archive);
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                Toast.makeText(requireContext(),
                        archive ? R.string.journal_archived_toast : R.string.journal_restored_toast,
                        Toast.LENGTH_SHORT).show();
                loadData();
            });
        });
    }
}
