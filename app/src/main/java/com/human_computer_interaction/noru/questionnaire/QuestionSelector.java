package com.human_computer_interaction.noru.questionnaire;

import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.suggestion.UserStressProfile;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public final class QuestionSelector {

    public static final int SESSION_SIZE = 5;

    private QuestionSelector() {
    }

    /**
     * Pick 5 questions for this user. Strategy:
     * 1. Read the last 2 sessions, build a set of recently-shown question IDs.
     * 2. Allocate slots across categories weighted by the user's stress profile
     *    (highest categories get more slots), with a floor of 1 per non-empty category.
     * 3. Inside each category, prefer items the user hasn't seen recently.
     */
    public static List<QuestionMeta> pickFive(UserStressProfile profile,
                                              List<QuestionnaireSession> recentSessions) {
        Set<String> recentIds = collectRecentIds(recentSessions, 2);

        // Slot allocation per category.
        Map<Category, Integer> slots = allocateSlots(profile);

        List<QuestionMeta> out = new ArrayList<>(SESSION_SIZE);
        Random random = new Random();

        for (Map.Entry<Category, Integer> entry : slots.entrySet()) {
            int n = entry.getValue();
            if (n <= 0) continue;
            List<QuestionMeta> pool = QuestionBank.inCategory(entry.getKey());
            if (pool.isEmpty()) continue;

            // Prefer unseen items first.
            List<QuestionMeta> unseen = new ArrayList<>();
            List<QuestionMeta> seen = new ArrayList<>();
            for (QuestionMeta q : pool) {
                if (recentIds.contains(q.id)) seen.add(q); else unseen.add(q);
            }
            Collections.shuffle(unseen, random);
            Collections.shuffle(seen, random);

            for (int i = 0; i < n; i++) {
                QuestionMeta pick = null;
                if (!unseen.isEmpty()) pick = unseen.remove(0);
                else if (!seen.isEmpty()) pick = seen.remove(0);
                if (pick != null) out.add(pick);
            }
        }

        // If allocation under-filled (e.g., all categories exhausted), backfill from any unseen.
        if (out.size() < SESSION_SIZE) {
            List<QuestionMeta> remaining = new ArrayList<>(QuestionBank.all());
            remaining.removeAll(out);
            Collections.shuffle(remaining, random);
            for (QuestionMeta q : remaining) {
                if (out.size() >= SESSION_SIZE) break;
                out.add(q);
            }
        }

        // Trim if we over-allocated.
        if (out.size() > SESSION_SIZE) {
            out = out.subList(0, SESSION_SIZE);
        }
        Collections.shuffle(out, random);
        return out;
    }

    private static Set<String> collectRecentIds(List<QuestionnaireSession> recent, int lookback) {
        Set<String> ids = new HashSet<>();
        if (recent == null) return ids;
        int limit = Math.min(lookback, recent.size());
        for (int i = 0; i < limit; i++) {
            String json = recent.get(i).questionIdsJson;
            if (json == null) continue;
            try {
                JSONArray arr = new JSONArray(json);
                for (int j = 0; j < arr.length(); j++) {
                    ids.add(arr.optString(j));
                }
            } catch (Exception ignored) {
            }
        }
        return ids;
    }

    /**
     * Allocate 5 slots across 4 categories. Each non-empty category starts with 1 slot
     * (floor), then remaining slots go to the categories with the highest profile scores.
     */
    private static Map<Category, Integer> allocateSlots(UserStressProfile profile) {
        Map<Category, Integer> result = new LinkedHashMap<>();
        for (Category c : Category.values()) result.put(c, 1);
        // 4 categories * 1 = 4 slots used. One more to give to the top category.
        Category top = profile.topCategory();
        result.put(top, result.get(top) + 1);
        return result;
    }
}
