package com.human_computer_interaction.noru.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREFS_NAME = "noru_prefs";

    private static final String KEY_CURRENT_USER_ID = "current_user_id";
    private static final String KEY_ONBOARDING_DONE = "onboarding_complete_";
    private static final String KEY_QUESTIONNAIRE_DONE = "questionnaire_complete_";
    private static final String KEY_STRESS_PROFILE = "stress_profile_";
    private static final String KEY_TOTAL_SESSIONS = "total_sessions_";

    private static final String KEY_LAST_CHECKIN_DATE = "last_checkin_date_";
    private static final String KEY_STREAK_COUNT = "streak_count_";
    private static final String KEY_STREAK_LAST_DATE = "streak_last_date_";
    private static final String KEY_UNLOCKED_BADGES = "unlocked_badges_";

    private static final String KEY_JOURNAL_SAVE_ENABLED = "journal_save_enabled_";
    private static final String KEY_JOURNAL_PIN_HASH = "journal_pin_hash_";
    private static final String KEY_JOURNAL_PIN_SALT = "journal_pin_salt_";
    private static final String KEY_PRACTICE_DURATION = "practice_duration_";
    private static final String KEY_PIN_PROMPT_DISMISSED = "pin_prompt_dismissed_";
    private static final String KEY_FIRST_JOURNAL_DATE = "first_journal_date_";

    public static final long NO_USER = -1L;

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // -------- Session --------

    public long getCurrentUserId() {
        return prefs.getLong(KEY_CURRENT_USER_ID, NO_USER);
    }

    public void setCurrentUserId(long userId) {
        prefs.edit().putLong(KEY_CURRENT_USER_ID, userId).apply();
    }

    public void clearSession() {
        prefs.edit().remove(KEY_CURRENT_USER_ID).apply();
    }

    // -------- Onboarding / questionnaire flags --------

    public boolean isOnboardingComplete(long userId) {
        return prefs.getBoolean(KEY_ONBOARDING_DONE + userId, false);
    }

    public void setOnboardingComplete(long userId, boolean complete) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE + userId, complete).apply();
    }

    public boolean isQuestionnaireComplete(long userId) {
        return prefs.getBoolean(KEY_QUESTIONNAIRE_DONE + userId, false);
    }

    public void setQuestionnaireComplete(long userId, boolean complete) {
        prefs.edit().putBoolean(KEY_QUESTIONNAIRE_DONE + userId, complete).apply();
    }

    // -------- Stress profile --------

    public String getStressProfileJson(long userId) {
        return prefs.getString(KEY_STRESS_PROFILE + userId, null);
    }

    public void setStressProfileJson(long userId, String json) {
        prefs.edit().putString(KEY_STRESS_PROFILE + userId, json).apply();
    }

    public int getTotalSessions(long userId) {
        return prefs.getInt(KEY_TOTAL_SESSIONS + userId, 0);
    }

    public void incrementSessions(long userId) {
        prefs.edit().putInt(KEY_TOTAL_SESSIONS + userId, getTotalSessions(userId) + 1).apply();
    }

    // -------- Daily check-in --------

    public String getLastCheckInDate(long userId) {
        return prefs.getString(KEY_LAST_CHECKIN_DATE + userId, null);
    }

    public void setLastCheckInDate(long userId, String isoDate) {
        prefs.edit().putString(KEY_LAST_CHECKIN_DATE + userId, isoDate).apply();
    }

    // -------- Streak --------

    public int getStreakCount(long userId) {
        return prefs.getInt(KEY_STREAK_COUNT + userId, 0);
    }

    public void setStreakCount(long userId, int count) {
        prefs.edit().putInt(KEY_STREAK_COUNT + userId, count).apply();
    }

    public String getStreakLastDate(long userId) {
        return prefs.getString(KEY_STREAK_LAST_DATE + userId, null);
    }

    public void setStreakLastDate(long userId, String isoDate) {
        prefs.edit().putString(KEY_STREAK_LAST_DATE + userId, isoDate).apply();
    }

    // -------- Badges --------

    public String getUnlockedBadgesJson(long userId) {
        return prefs.getString(KEY_UNLOCKED_BADGES + userId, null);
    }

    public void setUnlockedBadgesJson(long userId, String json) {
        prefs.edit().putString(KEY_UNLOCKED_BADGES + userId, json).apply();
    }

    // -------- Journal privacy --------

    public boolean isJournalSaveEnabled(long userId) {
        return prefs.getBoolean(KEY_JOURNAL_SAVE_ENABLED + userId, true);
    }

    public void setJournalSaveEnabled(long userId, boolean enabled) {
        prefs.edit().putBoolean(KEY_JOURNAL_SAVE_ENABLED + userId, enabled).apply();
    }

    public String getJournalPinHash(long userId) {
        return prefs.getString(KEY_JOURNAL_PIN_HASH + userId, null);
    }

    public String getJournalPinSalt(long userId) {
        return prefs.getString(KEY_JOURNAL_PIN_SALT + userId, null);
    }

    public void setJournalPin(long userId, String hash, String salt) {
        prefs.edit()
                .putString(KEY_JOURNAL_PIN_HASH + userId, hash)
                .putString(KEY_JOURNAL_PIN_SALT + userId, salt)
                .apply();
    }

    // -------- PIN prompt --------

    public boolean isPinPromptDismissed(long userId) {
        return prefs.getBoolean(KEY_PIN_PROMPT_DISMISSED + userId, false);
    }

    public void setPinPromptDismissed(long userId, boolean dismissed) {
        prefs.edit().putBoolean(KEY_PIN_PROMPT_DISMISSED + userId, dismissed).apply();
    }

    public String getFirstJournalDate(long userId) {
        return prefs.getString(KEY_FIRST_JOURNAL_DATE + userId, null);
    }

    public void setFirstJournalDateIfAbsent(long userId, String isoDate) {
        if (prefs.contains(KEY_FIRST_JOURNAL_DATE + userId)) return;
        prefs.edit().putString(KEY_FIRST_JOURNAL_DATE + userId, isoDate).apply();
    }

    // -------- Practice duration --------

    public int getPracticeDurationMin(long userId, String practiceId, int defaultMin) {
        return prefs.getInt(KEY_PRACTICE_DURATION + practiceId + "_" + userId, defaultMin);
    }

    public void setPracticeDurationMin(long userId, String practiceId, int minutes) {
        prefs.edit().putInt(KEY_PRACTICE_DURATION + practiceId + "_" + userId, minutes).apply();
    }

    public void clearJournalPin(long userId) {
        prefs.edit()
                .remove(KEY_JOURNAL_PIN_HASH + userId)
                .remove(KEY_JOURNAL_PIN_SALT + userId)
                .apply();
    }
}
