package com.human_computer_interaction.noru.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREFS_NAME = "noru_prefs";
    private static final String KEY_ONBOARDING_DONE = "onboarding_complete";
    private static final String KEY_QUESTIONNAIRE_DONE = "questionnaire_complete";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_TOTAL_SESSIONS = "total_sessions";

    private final SharedPreferences prefs;

    public PreferenceManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isOnboardingComplete() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingComplete(boolean complete) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, complete).apply();
    }

    public boolean isQuestionnaireComplete() {
        return prefs.getBoolean(KEY_QUESTIONNAIRE_DONE, false);
    }

    public void setQuestionnaireComplete(boolean complete) {
        prefs.edit().putBoolean(KEY_QUESTIONNAIRE_DONE, complete).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public void setUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    public int getTotalSessions() {
        return prefs.getInt(KEY_TOTAL_SESSIONS, 0);
    }

    public void incrementSessions() {
        prefs.edit().putInt(KEY_TOTAL_SESSIONS, getTotalSessions() + 1).apply();
    }
}
