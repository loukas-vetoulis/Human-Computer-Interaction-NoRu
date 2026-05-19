package com.human_computer_interaction.noru.mood;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.util.StressAnalyzer;

public enum MoodBand {
    CALM(R.string.mood_calm, R.color.mood_calm, R.string.mood_calm_blurb),
    STEADY(R.string.mood_steady, R.color.mood_steady, R.string.mood_steady_blurb),
    STRETCHED(R.string.mood_stretched, R.color.mood_stretched, R.string.mood_stretched_blurb),
    STORMY(R.string.mood_stormy, R.color.mood_stormy, R.string.mood_stormy_blurb);

    public final int labelRes;
    public final int colorRes;
    public final int blurbRes;

    MoodBand(int labelRes, int colorRes, int blurbRes) {
        this.labelRes = labelRes;
        this.colorRes = colorRes;
        this.blurbRes = blurbRes;
    }

    public static MoodBand fromQuestionnaireScore(int totalScore, int questionCount) {
        if (questionCount <= 0) return STEADY;
        double avg = ((double) totalScore) / questionCount;
        if (avg < 0.7) return CALM;
        if (avg < 1.4) return STEADY;
        if (avg < 2.2) return STRETCHED;
        return STORMY;
    }

    public static MoodBand fromJournalLevel(int stressLevel) {
        switch (stressLevel) {
            case StressAnalyzer.LEVEL_HIGH:
                return STORMY;
            case StressAnalyzer.LEVEL_MEDIUM:
                return STRETCHED;
            default:
                return CALM;
        }
    }
}
