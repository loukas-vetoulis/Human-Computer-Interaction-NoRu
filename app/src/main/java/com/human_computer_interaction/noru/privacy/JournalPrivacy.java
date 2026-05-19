package com.human_computer_interaction.noru.privacy;

import com.human_computer_interaction.noru.auth.PasswordHasher;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class JournalPrivacy {

    private final PreferenceManager prefs;

    public JournalPrivacy(PreferenceManager prefs) {
        this.prefs = prefs;
    }

    public boolean isSavingEnabled(long userId) {
        if (userId == PreferenceManager.NO_USER) return false;
        return prefs.isJournalSaveEnabled(userId);
    }

    public void setSavingEnabled(long userId, boolean enabled) {
        prefs.setJournalSaveEnabled(userId, enabled);
    }

    public boolean hasPin(long userId) {
        if (userId == PreferenceManager.NO_USER) return false;
        String hash = prefs.getJournalPinHash(userId);
        return hash != null && !hash.isEmpty();
    }

    public void setPin(long userId, String pin) {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(pin, salt);
        prefs.setJournalPin(userId, hash, salt);
    }

    public void clearPin(long userId) {
        prefs.clearJournalPin(userId);
    }

    public boolean verifyPin(long userId, String pin) {
        String hash = prefs.getJournalPinHash(userId);
        String salt = prefs.getJournalPinSalt(userId);
        if (hash == null || salt == null) return false;
        String computed = PasswordHasher.hash(pin, salt);
        return hash.equals(computed);
    }
}
