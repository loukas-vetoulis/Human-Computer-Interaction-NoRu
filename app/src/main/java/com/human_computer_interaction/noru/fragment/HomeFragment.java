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
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.database.entity.User;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.suggestion.LastReflectMemory;
import com.human_computer_interaction.noru.suggestion.SuggestionEngine;
import com.human_computer_interaction.noru.suggestion.UserStressProfile;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private PracticeData featured;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupGreeting(view);
        setupCheckInPill(view);
        setupFeatured(view);
        setupPracticeGrid(view);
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

    private void setupCheckInPill(View view) {
        TextView pill = view.findViewById(R.id.tvCheckInPill);
        if (pill == null) return;
        PreferenceManager prefs = new PreferenceManager(requireContext());
        long userId = prefs.getCurrentUserId();
        boolean done = userId != PreferenceManager.NO_USER
                && DateKey.today().equals(prefs.getLastCheckInDate(userId));
        pill.setVisibility(done ? View.VISIBLE : View.GONE);
    }

    private void setupFeatured(View view) {
        CardView card = view.findViewById(R.id.cardFeatured);
        MaterialButton btnStart = view.findViewById(R.id.btnStartPractice);
        TextView tvName = view.findViewById(R.id.tvFeaturedName);
        TextView tvSubtitle = view.findViewById(R.id.tvFeaturedSubtitle);
        TextView tvWhy = view.findViewById(R.id.tvFeaturedWhy);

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
                            .getRecentEntriesForUser(uid, 1);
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
                tvSubtitle.setText(featured.featuredMetaRes);
                tvWhy.setText(getString(R.string.featured_why_format, getString(suggestion.reasonRes)));
                View.OnClickListener openDetail = v ->
                        startActivity(HomeActivity.practiceDetailIntent(requireContext(), featured.id));
                card.setOnClickListener(openDetail);
                btnStart.setOnClickListener(openDetail);
            });
        });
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
