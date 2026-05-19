package com.human_computer_interaction.noru.gamification;

import com.human_computer_interaction.noru.R;

public final class StreakIcons {

    private StreakIcons() {
    }

    public static int forCount(int streakDays) {
        if (streakDays >= 7) return R.drawable.ic_streak_tree;
        if (streakDays >= 4) return R.drawable.ic_streak_sapling;
        if (streakDays >= 2) return R.drawable.ic_streak_sprout;
        return R.drawable.ic_streak_seed;
    }
}
