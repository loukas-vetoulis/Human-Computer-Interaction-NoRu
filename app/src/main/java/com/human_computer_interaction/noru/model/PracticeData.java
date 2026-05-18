package com.human_computer_interaction.noru.model;

import com.human_computer_interaction.noru.R;

import java.util.ArrayList;
import java.util.List;

public class PracticeData {

    public static final String ID_BREATHE = "breathe";
    public static final String ID_FOCUS = "focus";
    public static final String ID_GROUND = "ground";
    public static final String ID_REFLECT = "reflect";

    public final String id;
    public final PracticeType type;
    public final int nameRes;
    public final int durationMinutes;
    public final int levelRes;
    public final int descriptionRes;
    public final int iconRes;
    public final int featuredMetaRes;

    public PracticeData(String id, PracticeType type, int nameRes, int durationMinutes,
                        int levelRes, int descriptionRes, int iconRes, int featuredMetaRes) {
        this.id = id;
        this.type = type;
        this.nameRes = nameRes;
        this.durationMinutes = durationMinutes;
        this.levelRes = levelRes;
        this.descriptionRes = descriptionRes;
        this.iconRes = iconRes;
        this.featuredMetaRes = featuredMetaRes;
    }

    public static List<PracticeData> getAll() {
        List<PracticeData> list = new ArrayList<>();
        list.add(new PracticeData(ID_BREATHE, PracticeType.BREATHE,
                R.string.practice_breathe, 5, R.string.level_beginner,
                R.string.practice_breathe_desc, R.drawable.ic_breathe,
                R.string.featured_meta_breathe));
        list.add(new PracticeData(ID_FOCUS, PracticeType.FOCUS,
                R.string.practice_focus, 25, R.string.level_beginner,
                R.string.practice_focus_full_desc, R.drawable.ic_focus,
                R.string.featured_meta_focus));
        list.add(new PracticeData(ID_GROUND, PracticeType.GROUND,
                R.string.practice_ground, 3, R.string.level_beginner,
                R.string.practice_ground_desc, R.drawable.ic_morning,
                R.string.featured_meta_ground));
        list.add(new PracticeData(ID_REFLECT, PracticeType.REFLECT,
                R.string.practice_reflect, 3, R.string.level_beginner,
                R.string.practice_reflect_full_desc, R.drawable.ic_reflect,
                R.string.featured_meta_reflect));
        return list;
    }

    public static PracticeData getById(String id) {
        if (id == null) return getAll().get(0);
        for (PracticeData p : getAll()) {
            if (p.id.equals(id)) return p;
        }
        return getAll().get(0);
    }
}
