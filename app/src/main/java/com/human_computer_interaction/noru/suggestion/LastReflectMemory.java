package com.human_computer_interaction.noru.suggestion;

import java.util.HashMap;
import java.util.Map;

public final class LastReflectMemory {

    private static final Map<Long, Integer> CACHE = new HashMap<>();

    private LastReflectMemory() {
    }

    public static synchronized void put(long userId, int stressLevel) {
        CACHE.put(userId, stressLevel);
    }

    public static synchronized Integer get(long userId) {
        return CACHE.get(userId);
    }

    public static synchronized void clear(long userId) {
        CACHE.remove(userId);
    }
}
