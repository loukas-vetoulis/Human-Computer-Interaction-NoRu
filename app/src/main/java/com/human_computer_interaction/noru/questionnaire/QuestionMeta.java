package com.human_computer_interaction.noru.questionnaire;

public class QuestionMeta {
    public final String id;
    public final Category category;
    public final int stringRes;
    /** If true, higher answer = lower stress (we'll invert the score). */
    public final boolean reverseScored;

    public QuestionMeta(String id, Category category, int stringRes, boolean reverseScored) {
        this.id = id;
        this.category = category;
        this.stringRes = stringRes;
        this.reverseScored = reverseScored;
    }
}
