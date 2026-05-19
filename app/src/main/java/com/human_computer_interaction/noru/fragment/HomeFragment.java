package com.human_computer_interaction.noru.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.HomeActivity;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.adapter.PracticeAdapter;
import com.human_computer_interaction.noru.auth.AuthRepository;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.DailySuggestion;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.database.entity.User;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.privacy.PinSetupSheet;
import com.human_computer_interaction.noru.suggestion.LastReflectMemory;
import com.human_computer_interaction.noru.suggestion.SuggestionEngine;
import com.human_computer_interaction.noru.suggestion.TipEngine;
import com.human_computer_interaction.noru.suggestion.UserStressProfile;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private PracticeData featured;
    private boolean justCheckedIn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        justCheckedIn = getArguments() != null
                && getArguments().getBoolean(HomeActivity.EXTRA_JUST_CHECKED_IN, false);
        setupGreeting(view);
        setupPinPrompt(view);
        setupFeatured(view);
        setupPracticeGrid(view);
        setupSeeAll(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        View v = getView();
        if (v != null) {
            setupPinPrompt(v);
            setupFeatured(v);
        }
    }

    private void setupSeeAll(View view) {
        View tvSeeAll = view.findViewById(R.id.tvSeeAll);
        if (tvSeeAll == null) return;
        tvSeeAll.setOnClickListener(v -> {
            if (getActivity() instanceof HomeActivity) {
                ((HomeActivity) getActivity()).selectTab(R.id.nav_practices);
            }
        });
    }

    private void setupGreeting(View view) {
        TextView tvTime = view.findViewById(R.id.tvGreetingTime);
        TextView tvUser = view.findViewById(R.id.tvGreetingUser);

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingRes;
        if (hour < 12) greetingRes = R.string.good_morning;
        else if (hour < 18) greetingRes = R.string.good_afternoon;
        else greetingRes = R.string.good_evening;
        tvTime.setText(greetingRes);

        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        if (userId == PreferenceManager.NO_USER) {
            tvUser.setText(R.string.hello_friend);
            return;
        }
        AuthRepository repo = new AuthRepository(requireContext());
        DatabaseExecutor.run(() -> {
            User user = repo.findById(userId);
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                if (user != null && user.name != null && !user.name.isEmpty()) {
                    tvUser.setText(getString(R.string.hello_name_format, user.name));
                } else {
                    tvUser.setText(R.string.hello_friend);
                }
            });
        });
    }

    private void setupPinPrompt(View root) {
        View card = root.findViewById(R.id.cardPinPrompt);
        if (card == null) return;
        PreferenceManager prefs = new PreferenceManager(requireContext());
        long userId = prefs.getCurrentUserId();
        JournalPrivacy privacy = new JournalPrivacy(prefs);
        String firstJournal = prefs.getFirstJournalDate(userId);
        boolean patientGateOk = firstJournal != null
                && DateKey.daysBetween(firstJournal, DateKey.today()) >= 7;
        boolean show = userId != PreferenceManager.NO_USER
                && privacy.isSavingEnabled(userId)
                && !privacy.hasPin(userId)
                && !prefs.isPinPromptDismissed(userId)
                && patientGateOk;
        card.setVisibility(show ? View.VISIBLE : View.GONE);
        if (!show) return;
        card.findViewById(R.id.btnPinPromptSet).setOnClickListener(v ->
                PinSetupSheet.show(getParentFragmentManager(), () -> {
                    prefs.setPinPromptDismissed(userId, true);
                    card.setVisibility(View.GONE);
                }));
        card.findViewById(R.id.btnPinPromptLater).setOnClickListener(v -> {
            prefs.setPinPromptDismissed(userId, true);
            card.setVisibility(View.GONE);
        });
    }

    private void setupFeatured(View view) {
        CardView card = view.findViewById(R.id.cardFeatured);
        MaterialButton btnStart = view.findViewById(R.id.btnStartPractice);
        TextView tvName = view.findViewById(R.id.tvFeaturedName);
        TextView tvSubtitle = view.findViewById(R.id.tvFeaturedSubtitle);
        TextView tvWhy = view.findViewById(R.id.tvFeaturedWhy);
        TextView tvFreshness = view.findViewById(R.id.tvFeaturedFreshness);
        if (tvFreshness != null) {
            tvFreshness.setVisibility(justCheckedIn ? View.VISIBLE : View.GONE);
        }

        PreferenceManager prefs = new PreferenceManager(requireContext());
        long userId = prefs.getCurrentUserId();
        UserStressProfile profile = userId == PreferenceManager.NO_USER
                ? new UserStressProfile()
                : UserStressProfile.load(prefs, userId);

        long uid = userId;
        DatabaseExecutor.run(() -> {
            Integer journalStress = null;
            if (uid != PreferenceManager.NO_USER) {
                JournalPrivacy privacy = new JournalPrivacy(prefs);
                if (privacy.isSavingEnabled(uid)) {
                    List<JournalEntry> recent = AppDatabase.getInstance(
                            requireContext().getApplicationContext()).journalDao()
                            .getRecentForSignal(uid, 1);
                    if (recent != null && !recent.isEmpty()
                            && DateKey.today().equals(DateKey.forTimestamp(recent.get(0).timestamp))) {
                        journalStress = recent.get(0).detectedStressLevel;
                    }
                }
                if (journalStress == null) {
                    journalStress = LastReflectMemory.get(uid);
                }
            }
            final Integer finalJournalStress = journalStress;
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                SuggestionEngine.Suggestion suggestion =
                        SuggestionEngine.recommend(profile, finalJournalStress);
                featured = PracticeData.getById(suggestion.practiceId);
                tvName.setText(featured.nameRes);

                String subtitle = getString(featured.featuredMetaRes);
                boolean checkedInToday = uid != PreferenceManager.NO_USER
                        && DateKey.today().equals(prefs.getLastCheckInDate(uid));
                if (checkedInToday) {
                    subtitle = subtitle + "  ·  " + getString(R.string.featured_subtitle_checkin_done);
                }
                tvSubtitle.setText(subtitle);

                tvWhy.setText(getString(R.string.featured_why_format, getString(suggestion.reasonRes)));
                View.OnClickListener openDetail = v ->
                        startActivity(HomeActivity.practiceDetailIntent(requireContext(), featured.id));
                card.setOnClickListener(openDetail);
                btnStart.setOnClickListener(openDetail);
                persistTodaySuggestion(uid, suggestion);

                TextView tvFeaturedTip = view.findViewById(R.id.tvFeaturedTip);
                if (tvFeaturedTip != null) {
                    int tipRes = TipEngine.pickTipRes(profile, finalJournalStress, TipEngine.nowBucket());
                    tvFeaturedTip.setText(tipRes);
                }
            });
        });
    }

    private void persistTodaySuggestion(long uid, SuggestionEngine.Suggestion suggestion) {
        if (uid == PreferenceManager.NO_USER || suggestion == null) return;
        String resName;
        try {
            resName = getResources().getResourceEntryName(suggestion.reasonRes);
        } catch (Exception e) {
            resName = "reason_baseline";
        }
        DailySuggestion row = new DailySuggestion();
        row.userId = uid;
        row.dateKey = DateKey.today();
        row.practiceId = suggestion.practiceId;
        row.reasonResName = resName;
        DatabaseExecutor.run(() ->
                AppDatabase.getInstance(requireContext().getApplicationContext())
                        .dailySuggestionDao().upsert(row));
    }

    private void setupPracticeGrid(View view) {
        RecyclerView rv = view.findViewById(R.id.rvPractices);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        List<PracticeData> practices = PracticeData.getAll();
        PracticeAdapter adapter = new PracticeAdapter(practices, practice ->
                startActivity(HomeActivity.practiceDetailIntent(requireContext(), practice.id)));
        rv.setAdapter(adapter);
    }
}
