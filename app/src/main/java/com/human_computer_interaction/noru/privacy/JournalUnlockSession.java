package com.human_computer_interaction.noru.privacy;

import java.util.HashSet;
import java.util.Set;

public final class JournalUnlockSession {

    private static final Set<Long> UNLOCKED = new HashSet<>();

    private JournalUnlockSession() {
    }

    public static synchronized boolean isUnlocked(long userId) {
        return UNLOCKED.contains(userId);
    }

    public static synchronized void unlock(long userId) {
        UNLOCKED.add(userId);
    }

    public static synchronized void lock(long userId) {
        UNLOCKED.remove(userId);
    }

    public static synchronized void clearAll() {
        UNLOCKED.clear();
    }
}
