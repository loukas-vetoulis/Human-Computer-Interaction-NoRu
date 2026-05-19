package com.human_computer_interaction.noru.suggestion;

import com.human_computer_interaction.noru.questionnaire.Category;
import com.human_computer_interaction.noru.util.PreferenceManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.EnumMap;
import java.util.Map;

/**
 * Per-user rolling per-category stress averages, persisted via PreferenceManager
 * as a small JSON blob. Range: 0..3 per category (matches the per-answer scale).
 */
public class UserStressProfile {

    private static final double BLEND_OLD = 0.6;
    private static final double BLEND_NEW = 0.4;

    private final Map<Category, Double> averages = new EnumMap<>(Category.class);

    public UserStressProfile() {
        for (Category c : Category.values()) averages.put(c, 0.0);
    }

    public double get(Category c) {
        return averages.get(c);
    }

    public Category topCategory() {
        Category top = Category.OVERWHELM;
        double max = -1;
        for (Map.Entry<Category, Double> e : averages.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                top = e.getKey();
            }
        }
        return top;
    }

    public void blendIn(Map<Category, Double> sessionAverages) {
        blendIn(sessionAverages, BLEND_NEW);
    }

    public void blendIn(Map<Category, Double> sessionAverages, double incomingWeight) {
        double clamped = Math.max(0.0, Math.min(1.0, incomingWeight));
        double oldWeight = 1.0 - clamped;
        for (Category c : Category.values()) {
            Double current = averages.get(c);
            Double incoming = sessionAverages.get(c);
            if (incoming == null) continue;
            averages.put(c, oldWeight * current + clamped * incoming);
        }
    }

    public String toJson() {
        JSONObject json = new JSONObject();
        try {
            for (Map.Entry<Category, Double> e : averages.entrySet()) {
                json.put(e.getKey().name(), e.getValue());
            }
        } catch (JSONException ignored) {
        }
        return json.toString();
    }

    public static UserStressProfile load(PreferenceManager prefs, long userId) {
        UserStressProfile profile = new UserStressProfile();
        String json = prefs.getStressProfileJson(userId);
        if (json == null) return profile;
        try {
            JSONObject obj = new JSONObject(json);
            for (Category c : Category.values()) {
                if (obj.has(c.name())) {
                    profile.averages.put(c, obj.getDouble(c.name()));
                }
            }
        } catch (JSONException ignored) {
        }
        return profile;
    }

    public void save(PreferenceManager prefs, long userId) {
        prefs.setStressProfileJson(userId, toJson());
    }
}
