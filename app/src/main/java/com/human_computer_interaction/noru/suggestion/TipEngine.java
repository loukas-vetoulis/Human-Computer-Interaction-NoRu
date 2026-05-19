package com.human_computer_interaction.noru.suggestion;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.questionnaire.Category;
import com.human_computer_interaction.noru.util.StressAnalyzer;

import java.util.Calendar;

public final class TipEngine {

    public enum TimeOfDay { MORNING, AFTERNOON, EVENING }

    private TipEngine() {
    }

    public static TimeOfDay nowBucket() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return TimeOfDay.MORNING;
        if (hour < 18) return TimeOfDay.AFTERNOON;
        return TimeOfDay.EVENING;
    }

    public static int pickTipRes(UserStressProfile profile, Integer journalStress, TimeOfDay tod) {
        Category top = profile.topCategory();
        double topScore = profile.get(top);
        boolean strong = topScore > 1.4;
        boolean journalHigh = journalStress != null && journalStress >= StressAnalyzer.LEVEL_MEDIUM;

        if (journalHigh) {
            if (tod == TimeOfDay.EVENING) return R.string.tip_journal_high_evening;
            return R.string.tip_journal_high_general;
        }

        if (!strong && topScore <= 0.5) {
            switch (tod) {
                case MORNING: return R.string.tip_calm_morning;
                case EVENING: return R.string.tip_calm_evening;
                default: return R.string.tip_calm_afternoon;
            }
        }

        switch (top) {
            case OVERWHELM:
                return tod == TimeOfDay.EVENING ? R.string.tip_overwhelm_evening : R.string.tip_overwhelm_general;
            case FOCUS:
                return tod == TimeOfDay.MORNING ? R.string.tip_focus_morning : R.string.tip_focus_general;
            case MOOD:
                return tod == TimeOfDay.EVENING ? R.string.tip_mood_evening : R.string.tip_mood_general;
            case SLEEP:
                return tod == TimeOfDay.EVENING ? R.string.tip_sleep_evening : R.string.tip_sleep_general;
            default:
                return R.string.tip_default;
        }
    }
}
