package com.human_computer_interaction.noru.gamification;

import android.content.Context;
import android.view.Gravity;
import android.widget.Toast;

import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.util.PreferenceManager;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.EnumSet;
import java.util.Set;

public final class BadgeManager {

    private BadgeManager() {
    }

    public static Set<Badge> getUnlocked(PreferenceManager prefs, long userId) {
        EnumSet<Badge> result = EnumSet.noneOf(Badge.class);
        String json = prefs.getUnlockedBadgesJson(userId);
        if (json == null || json.isEmpty()) return result;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                String name = arr.optString(i, null);
                if (name == null) continue;
                try {
                    result.add(Badge.valueOf(name));
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (JSONException ignored) {
        }
        return result;
    }

    public static boolean unlock(Context context, long userId, Badge badge) {
        if (userId == PreferenceManager.NO_USER) return false;
        PreferenceManager prefs = new PreferenceManager(context);
        Set<Badge> unlocked = getUnlocked(prefs, userId);
        if (unlocked.contains(badge)) return false;
        unlocked.add(badge);
        JSONArray arr = new JSONArray();
        for (Badge b : unlocked) arr.put(b.name());
        prefs.setUnlockedBadgesJson(userId, arr.toString());

        String message = context.getString(R.string.badge_unlocked_format,
                context.getString(badge.titleRes));
        Toast toast = Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 200);
        toast.show();
        return true;
    }
}
