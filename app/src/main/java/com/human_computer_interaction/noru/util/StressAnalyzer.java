package com.human_computer_interaction.noru.util;

public final class StressAnalyzer {

    public static final int LEVEL_LOW = 0;
    public static final int LEVEL_MEDIUM = 1;
    public static final int LEVEL_HIGH = 2;

    private static final String[] STRESS_KEYWORDS = {
            "stress", "stressed", "anxious", "anxiety", "overwhelmed", "exhausted",
            "worried", "worry", "panic", "tired", "burnout", "burned out",
            "deadline", "pressure", "nervous", "frustrated", "angry", "hopeless",
            "failing", "lost", "confused", "scared", "afraid", "dread", "miserable",
            "depressed", "terrible", "awful", "horrible", "cant cope", "can't cope",
            "too much", "behind", "fail", "fear", "upset", "sad", "lonely", "alone",
            "hate", "tense", "headache", "cry", "crying"
    };

    private static final String[] POSITIVE_KEYWORDS = {
            "happy", "calm", "relaxed", "good", "great", "fine", "okay", "ok",
            "peaceful", "motivated", "productive", "confident", "grateful",
            "refreshed", "rested", "excited", "hopeful", "proud", "energized",
            "joy", "joyful", "love", "smile", "laugh", "wonderful", "amazing",
            "fantastic", "balanced", "centered", "content", "satisfied"
    };

    private StressAnalyzer() {
    }

    public static int analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return LEVEL_LOW;
        }
        String lower = text.toLowerCase();
        int stressCount = countKeywordMatches(lower, STRESS_KEYWORDS);
        int positiveCount = countKeywordMatches(lower, POSITIVE_KEYWORDS);
        int netScore = stressCount - positiveCount;
        if (netScore >= 3) return LEVEL_HIGH;
        if (netScore >= 1) return LEVEL_MEDIUM;
        return LEVEL_LOW;
    }

    private static int countKeywordMatches(String text, String[] keywords) {
        int count = 0;
        for (String keyword : keywords) {
            int idx = 0;
            while ((idx = text.indexOf(keyword, idx)) != -1) {
                count++;
                idx += keyword.length();
            }
        }
        return count;
    }

    public static String getLevelLabel(int level) {
        switch (level) {
            case LEVEL_HIGH:
                return "High";
            case LEVEL_MEDIUM:
                return "Medium";
            default:
                return "Low";
        }
    }
}
