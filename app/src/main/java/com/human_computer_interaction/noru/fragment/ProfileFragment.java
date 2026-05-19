package com.human_computer_interaction.noru.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.SettingsActivity;
import com.human_computer_interaction.noru.auth.AuthActivity;
import com.human_computer_interaction.noru.auth.AuthRepository;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.User;
import com.human_computer_interaction.noru.gamification.Badge;
import com.human_computer_interaction.noru.gamification.BadgeManager;
import com.human_computer_interaction.noru.gamification.StreakIcons;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.privacy.JournalUnlockSession;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Set;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        ImageView ivStreak = view.findViewById(R.id.ivStreakIcon);
        TextView tvStreakCount = view.findViewById(R.id.tvStreakCount);
        TextView tvStreakBlurb = view.findViewById(R.id.tvStreakBlurb);
        TextView tvStreakNext = view.findViewById(R.id.tvStreakNext);
        TextView tvTotalSessions = view.findViewById(R.id.tvTotalSessions);
        TextView tvJournalCount = view.findViewById(R.id.tvJournalCount);
        View cardReflections = view.findViewById(R.id.cardReflections);
        View cardBadgesPreview = view.findViewById(R.id.cardBadgesPreview);
        TextView tvBadgesCount = view.findViewById(R.id.tvBadgesCount);
        LinearLayout badgesPreviewRow = view.findViewById(R.id.badgesPreviewRow);
        MaterialButton btnSettings = view.findViewById(R.id.btnSettings);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        PreferenceManager prefs = new PreferenceManager(requireContext());
        long userId = prefs.getCurrentUserId();

        int streak = prefs.getStreakCount(userId);
        tvStreakCount.setText(String.valueOf(streak));
        ivStreak.setImageResource(StreakIcons.forCount(streak));
        tvStreakBlurb.setText(streakBlurb(streak));
        Badge nextMilestone = Badge.nextStreakMilestone(streak);
        if (nextMilestone != null) {
            int target = (nextMilestone == Badge.STREAK_3) ? 3
                    : (nextMilestone == Badge.STREAK_7) ? 7 : 14;
            tvStreakNext.setVisibility(View.VISIBLE);
            tvStreakNext.setText(getString(R.string.streak_next_milestone_format,
                    target - streak, getString(nextMilestone.titleRes)));
        } else {
            tvStreakNext.setVisibility(View.GONE);
        }

        tvTotalSessions.setText(String.valueOf(prefs.getTotalSessions(userId)));

        boolean journalingOn = new JournalPrivacy(prefs).isSavingEnabled(userId);
        cardReflections.setVisibility(journalingOn ? View.VISIBLE : View.GONE);

        Set<Badge> unlocked = BadgeManager.getUnlocked(prefs, userId);
        tvBadgesCount.setText(getString(R.string.badges_count_format, unlocked.size(), Badge.values().length));
        renderBadgesPreview(badgesPreviewRow, unlocked);
        cardBadgesPreview.setOnClickListener(v ->
                startActivity(new android.content.Intent(requireContext(),
                        com.human_computer_interaction.noru.BadgesActivity.class)));

        if (userId != PreferenceManager.NO_USER) {
            AuthRepository repo = new AuthRepository(requireContext());
            DatabaseExecutor.run(() -> {
                User user = repo.findById(userId);
                AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
                int journals = db.journalDao().getTotalCountForUser(userId);
                DatabaseExecutor.runOnMainThread(() -> {
                    if (!isAdded()) return;
                    if (user != null && user.name != null && !user.name.isEmpty()) {
                        tvProfileName.setText(user.name);
                    }
                    tvJournalCount.setText(String.valueOf(journals));
                });
            });
        }

        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), SettingsActivity.class)));

        btnLogout.setOnClickListener(v -> {
            JournalUnlockSession.clearAll();
            prefs.clearSession();
            Intent intent = new Intent(requireContext(), AuthActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) onViewCreated(getView(), null);
    }

    private CharSequence streakBlurb(int streak) {
        if (streak <= 0) return getString(R.string.streak_blurb_zero);
        if (streak == 1) return getString(R.string.streak_blurb_one);
        return getString(R.string.streak_blurb_many, streak);
    }

    private void renderBadgesPreview(LinearLayout row, Set<Badge> unlocked) {
        row.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int shown = 0;
        int maxShown = 5;
        Badge[] all = Badge.values();
        for (Badge b : all) {
            if (!unlocked.contains(b)) continue;
            if (shown >= maxShown) break;
            row.addView(buildPreviewIcon(b, true, density, shown > 0));
            shown++;
        }
        for (Badge b : all) {
            if (shown >= maxShown) break;
            if (unlocked.contains(b)) continue;
            row.addView(buildPreviewIcon(b, false, density, shown > 0));
            shown++;
        }
    }

    private View buildPreviewIcon(Badge b, boolean isUnlocked, float density, boolean addMargin) {
        android.widget.ImageView iv = new android.widget.ImageView(requireContext());
        iv.setImageResource(b.iconRes);
        iv.setAlpha(isUnlocked ? 1f : 0.3f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                (int) (36 * density), (int) (36 * density));
        if (addMargin) lp.leftMargin = (int) (10 * density);
        iv.setLayoutParams(lp);
        return iv;
    }

    private void renderBadgesUNUSED(LinearLayout container, Set<Badge> unlocked) {
        container.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        Badge[] all = Badge.values();
        for (Badge b : all) {
            boolean isUnlocked = unlocked.contains(b);

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding((int) (10 * density), (int) (10 * density),
                    (int) (10 * density), (int) (10 * density));
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            TextView icon = new TextView(requireContext());
            icon.setText(isUnlocked ? "✓" : "○");
            icon.setTextSize(18f);
            icon.setTextColor(ContextCompat.getColor(requireContext(),
                    isUnlocked ? R.color.noru_green_900 : R.color.noru_muted));
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                    (int) (24 * density), LinearLayout.LayoutParams.WRAP_CONTENT);
            iconLp.rightMargin = (int) (12 * density);
            icon.setLayoutParams(iconLp);
            row.addView(icon);

            LinearLayout textCol = new LinearLayout(requireContext());
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView title = new TextView(requireContext());
            title.setText(b.titleRes);
            title.setTextSize(14f);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setTextColor(ContextCompat.getColor(requireContext(),
                    isUnlocked ? R.color.noru_ink : R.color.noru_muted));
            textCol.addView(title);

            TextView hint = new TextView(requireContext());
            hint.setTextSize(12f);
            hint.setTextColor(ContextCompat.getColor(requireContext(), R.color.noru_muted));
            if (isUnlocked) {
                hint.setText(b.descriptionRes);
            } else {
                hint.setText(b.progressHint(requireContext(), userId));
            }
            textCol.addView(hint);

            row.addView(textCol);
            container.addView(row);
        }
    }
}
