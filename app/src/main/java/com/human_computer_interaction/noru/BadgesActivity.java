package com.human_computer_interaction.noru;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.human_computer_interaction.noru.gamification.Badge;
import com.human_computer_interaction.noru.gamification.BadgeManager;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Set;

public class BadgesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_badges);

        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvSummary = findViewById(R.id.tvBadgesSummary);
        LinearLayout list = findViewById(R.id.badgesList);

        btnBack.setOnClickListener(v -> finish());

        PreferenceManager prefs = new PreferenceManager(this);
        long userId = prefs.getCurrentUserId();
        Set<Badge> unlocked = BadgeManager.getUnlocked(prefs, userId);

        Badge[] all = Badge.values();
        tvSummary.setText(getString(R.string.badges_summary_format, unlocked.size(), all.length));

        float density = getResources().getDisplayMetrics().density;
        for (Badge b : all) {
            list.addView(buildRow(b, unlocked.contains(b), userId, density));
        }
    }

    private View buildRow(Badge b, boolean isUnlocked, long userId, float density) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding((int) (10 * density), (int) (12 * density),
                (int) (10 * density), (int) (12 * density));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        ImageView icon = new ImageView(this);
        icon.setImageResource(b.iconRes);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                (int) (40 * density), (int) (40 * density));
        iconLp.rightMargin = (int) (14 * density);
        icon.setLayoutParams(iconLp);
        icon.setAlpha(isUnlocked ? 1f : 0.35f);
        row.addView(icon);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText(b.titleRes);
        title.setTextSize(15f);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(ContextCompat.getColor(this,
                isUnlocked ? R.color.noru_ink : R.color.noru_muted));
        textCol.addView(title);

        TextView hint = new TextView(this);
        hint.setTextSize(12f);
        hint.setTextColor(ContextCompat.getColor(this, R.color.noru_muted));
        if (isUnlocked) {
            hint.setText(b.descriptionRes);
        } else {
            hint.setText(b.progressHint(this, userId));
        }
        textCol.addView(hint);

        row.addView(textCol);

        TextView state = new TextView(this);
        state.setText(isUnlocked ? "✓" : "○");
        state.setTextSize(20f);
        state.setTextColor(ContextCompat.getColor(this,
                isUnlocked ? R.color.noru_green_900 : R.color.noru_muted));
        row.addView(state);

        return row;
    }
}
