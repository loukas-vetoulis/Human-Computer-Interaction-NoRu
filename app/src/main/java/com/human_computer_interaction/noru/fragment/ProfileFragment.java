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
        TextView tvTotalSessions = view.findViewById(R.id.tvTotalSessions);
        TextView tvJournalCount = view.findViewById(R.id.tvJournalCount);
        View cardReflections = view.findViewById(R.id.cardReflections);
        LinearLayout badgesRow = view.findViewById(R.id.badgesRow);
        MaterialButton btnSettings = view.findViewById(R.id.btnSettings);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        PreferenceManager prefs = new PreferenceManager(requireContext());
        long userId = prefs.getCurrentUserId();

        int streak = prefs.getStreakCount(userId);
        tvStreakCount.setText(String.valueOf(streak));
        ivStreak.setImageResource(StreakIcons.forCount(streak));
        tvStreakBlurb.setText(streakBlurb(streak));

        tvTotalSessions.setText(String.valueOf(prefs.getTotalSessions(userId)));

        boolean journalingOn = new JournalPrivacy(prefs).isSavingEnabled(userId);
        cardReflections.setVisibility(journalingOn ? View.VISIBLE : View.GONE);

        renderBadges(badgesRow, BadgeManager.getUnlocked(prefs, userId));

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

    private void renderBadges(LinearLayout row, Set<Badge> unlocked) {
        row.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        Badge[] all = Badge.values();
        for (int i = 0; i < all.length; i++) {
            Badge b = all[i];
            boolean isUnlocked = unlocked.contains(b);
            TextView chip = new TextView(requireContext());
            chip.setText(b.titleRes);
            chip.setTextSize(12f);
            chip.setBackgroundResource(isUnlocked ? R.drawable.bg_badge_unlocked : R.drawable.bg_badge_locked);
            chip.setTextColor(ContextCompat.getColor(requireContext(),
                    isUnlocked ? R.color.noru_green_900 : R.color.noru_muted));
            chip.setPadding((int) (12 * density), (int) (6 * density),
                    (int) (12 * density), (int) (6 * density));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = (int) (8 * density);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> Toast.makeText(requireContext(),
                    b.descriptionRes, Toast.LENGTH_SHORT).show());
            row.addView(chip);
        }
    }
}
