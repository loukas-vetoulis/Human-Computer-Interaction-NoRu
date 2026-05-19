package com.human_computer_interaction.noru.gamification;

import android.content.Context;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.util.PreferenceManager;

public enum Badge {
    FIRST_CHECKIN(R.string.badge_first_checkin, R.string.badge_first_checkin_desc, R.drawable.ic_streak_seed),
    STREAK_3(R.string.badge_streak_3, R.string.badge_streak_3_desc, R.drawable.ic_streak_sprout),
    STREAK_7(R.string.badge_streak_7, R.string.badge_streak_7_desc, R.drawable.ic_streak_sapling),
    STREAK_14(R.string.badge_streak_14, R.string.badge_streak_14_desc, R.drawable.ic_streak_tree),
    TRIED_BREATHE(R.string.badge_tried_breathe, R.string.badge_tried_breathe_desc, R.drawable.ic_breathe),
    TRIED_GROUND(R.string.badge_tried_ground, R.string.badge_tried_ground_desc, R.drawable.ic_morning),
    TRIED_FOCUS(R.string.badge_tried_focus, R.string.badge_tried_focus_desc, R.drawable.ic_focus),
    TRIED_REFLECT(R.string.badge_tried_reflect, R.string.badge_tried_reflect_desc, R.drawable.ic_reflect),
    FIRST_REFLECTION(R.string.badge_first_reflection, R.string.badge_first_reflection_desc, R.drawable.ic_reflect);

    public final int titleRes;
    public final int descriptionRes;
    public final int iconRes;

    Badge(int titleRes, int descriptionRes, int iconRes) {
        this.titleRes = titleRes;
        this.descriptionRes = descriptionRes;
        this.iconRes = iconRes;
    }

    public String progressHint(Context context, long userId) {
        PreferenceManager prefs = new PreferenceManager(context);
        int streak = prefs.getStreakCount(userId);
        switch (this) {
            case STREAK_3:
                return context.getString(R.string.badge_progress_streak_format, Math.min(streak, 3), 3);
            case STREAK_7:
                return context.getString(R.string.badge_progress_streak_format, Math.min(streak, 7), 7);
            case STREAK_14:
                return context.getString(R.string.badge_progress_streak_format, Math.min(streak, 14), 14);
            case TRIED_BREATHE:
                return context.getString(R.string.badge_progress_try_format, context.getString(R.string.practice_breathe));
            case TRIED_GROUND:
                return context.getString(R.string.badge_progress_try_format, context.getString(R.string.practice_ground));
            case TRIED_FOCUS:
                return context.getString(R.string.badge_progress_try_format, context.getString(R.string.practice_focus));
            case TRIED_REFLECT:
                return context.getString(R.string.badge_progress_try_format, context.getString(R.string.practice_reflect));
            case FIRST_REFLECTION:
                return context.getString(R.string.badge_progress_first_reflection);
            case FIRST_CHECKIN:
            default:
                return context.getString(R.string.badge_progress_first_checkin);
        }
    }

    public static Badge nextStreakMilestone(int streakCount) {
        if (streakCount < 3) return STREAK_3;
        if (streakCount < 7) return STREAK_7;
        if (streakCount < 14) return STREAK_14;
        return null;
    }
}
