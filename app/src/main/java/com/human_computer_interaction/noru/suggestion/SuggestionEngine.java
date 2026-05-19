package com.human_computer_interaction.noru.suggestion;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.questionnaire.Category;
import com.human_computer_interaction.noru.util.StressAnalyzer;

public final class SuggestionEngine {

    public static class Suggestion {
        public final String practiceId;
        public final int reasonRes;

        public Suggestion(String practiceId, int reasonRes) {
            this.practiceId = practiceId;
            this.reasonRes = reasonRes;
        }
    }

    private SuggestionEngine() {
    }

    public static Suggestion recommend(UserStressProfile profile) {
        return recommend(profile, null);
    }

    public static Suggestion recommend(UserStressProfile profile, Integer latestJournalStress) {
        Category top = profile.topCategory();
        double topScore = profile.get(top);

        if (latestJournalStress != null) {
            if (latestJournalStress == StressAnalyzer.LEVEL_HIGH) {
                if (top == Category.OVERWHELM || top == Category.MOOD) {
                    return new Suggestion(PracticeData.ID_BREATHE, R.string.reason_journal_high);
                }
                return new Suggestion(PracticeData.ID_GROUND, R.string.reason_journal_anxious);
            }
            if (latestJournalStress == StressAnalyzer.LEVEL_LOW && topScore <= 1.0) {
                return new Suggestion(PracticeData.ID_REFLECT, R.string.reason_journal_calm);
            }
        }

        if (topScore <= 0.01) {
            return new Suggestion(PracticeData.ID_BREATHE, R.string.reason_baseline);
        }

        switch (top) {
            case OVERWHELM:
                return new Suggestion(PracticeData.ID_BREATHE, R.string.reason_overwhelm);
            case FOCUS:
                return new Suggestion(PracticeData.ID_FOCUS, R.string.reason_focus);
            case MOOD:
                return new Suggestion(PracticeData.ID_REFLECT, R.string.reason_mood);
            case SLEEP:
                return new Suggestion(PracticeData.ID_GROUND, R.string.reason_sleep);
            default:
                return new Suggestion(PracticeData.ID_BREATHE, R.string.reason_baseline);
        }
    }
}
