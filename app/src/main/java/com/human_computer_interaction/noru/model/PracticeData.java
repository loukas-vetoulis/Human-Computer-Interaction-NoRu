package com.human_computer_interaction.noru.model;

import com.human_computer_interaction.noru.R;

import java.util.ArrayList;
import java.util.List;

public class PracticeData {

    public static final String ID_BREATHE = "breathe";
    public static final String ID_FOCUS = "focus";
    public static final String ID_MORNING = "morning";
    public static final String ID_REFLECT = "reflect";

    public final String id;
    public final int nameRes;
    public final int durationMinutes;
    public final int levelRes;
    public final int descriptionRes;
    public final int iconRes;

    public PracticeData(String id, int nameRes, int durationMinutes,
                        int levelRes, int descriptionRes, int iconRes) {
        this.id = id;
        this.nameRes = nameRes;
        this.durationMinutes = durationMinutes;
        this.levelRes = levelRes;
        this.descriptionRes = descriptionRes;
        this.iconRes = iconRes;
    }

    public static List<PracticeData> getAll() {
        List<PracticeData> list = new ArrayList<>();
        list.add(new PracticeData(ID_BREATHE, R.string.practice_breathe, 5,
                R.string.level_beginner, R.string.practice_breathe_desc, R.drawable.ic_breathe));
        list.add(new PracticeData(ID_FOCUS, R.string.practice_focus, 12,
                R.string.level_beginner, R.string.practice_focus_desc, R.drawable.ic_focus));
        list.add(new PracticeData(ID_MORNING, R.string.practice_morning, 8,
                R.string.level_beginner, R.string.practice_morning_desc, R.drawable.ic_morning));
        list.add(new PracticeData(ID_REFLECT, R.string.practice_reflect, 3,
                R.string.level_beginner, R.string.practice_reflect_desc, R.drawable.ic_reflect));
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
