package com.human_computer_interaction.noru.gamification;

import com.human_computer_interaction.noru.R;

public enum Badge {
    FIRST_CHECKIN(R.string.badge_first_checkin, R.string.badge_first_checkin_desc),
    STREAK_3(R.string.badge_streak_3, R.string.badge_streak_3_desc),
    STREAK_7(R.string.badge_streak_7, R.string.badge_streak_7_desc),
    STREAK_14(R.string.badge_streak_14, R.string.badge_streak_14_desc),
    TRIED_BREATHE(R.string.badge_tried_breathe, R.string.badge_tried_breathe_desc),
    TRIED_GROUND(R.string.badge_tried_ground, R.string.badge_tried_ground_desc),
    TRIED_FOCUS(R.string.badge_tried_focus, R.string.badge_tried_focus_desc),
    TRIED_REFLECT(R.string.badge_tried_reflect, R.string.badge_tried_reflect_desc),
    FIRST_REFLECTION(R.string.badge_first_reflection, R.string.badge_first_reflection_desc);

    public final int titleRes;
    public final int descriptionRes;

    Badge(int titleRes, int descriptionRes) {
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
    }
}
