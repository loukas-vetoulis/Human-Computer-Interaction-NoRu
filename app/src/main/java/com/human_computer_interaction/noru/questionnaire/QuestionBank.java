package com.human_computer_interaction.noru.questionnaire;

import com.human_computer_interaction.noru.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class QuestionBank {

    private static final List<QuestionMeta> ALL;
    private static final Map<String, QuestionMeta> BY_ID;

    static {
        List<QuestionMeta> list = new ArrayList<>();
        list.add(new QuestionMeta("ov1", Category.OVERWHELM, R.string.q_overwhelm_1, false));
        list.add(new QuestionMeta("ov2", Category.OVERWHELM, R.string.q_overwhelm_2, false));
        list.add(new QuestionMeta("ov3", Category.OVERWHELM, R.string.q_overwhelm_3, false));
        list.add(new QuestionMeta("fo1", Category.FOCUS, R.string.q_focus_1, false));
        list.add(new QuestionMeta("fo2", Category.FOCUS, R.string.q_focus_2, false));
        list.add(new QuestionMeta("fo3", Category.FOCUS, R.string.q_focus_3, true));
        list.add(new QuestionMeta("sl1", Category.SLEEP, R.string.q_sleep_1, false));
        list.add(new QuestionMeta("sl2", Category.SLEEP, R.string.q_sleep_2, false));
        list.add(new QuestionMeta("mo1", Category.MOOD, R.string.q_mood_1, false));
        list.add(new QuestionMeta("mo2", Category.MOOD, R.string.q_mood_2, false));
        ALL = Collections.unmodifiableList(list);

        Map<String, QuestionMeta> map = new HashMap<>();
        for (QuestionMeta q : list) map.put(q.id, q);
        BY_ID = Collections.unmodifiableMap(map);
    }

    private QuestionBank() {
    }

    public static List<QuestionMeta> all() {
        return ALL;
    }

    public static QuestionMeta byId(String id) {
        return BY_ID.get(id);
    }

    public static List<QuestionMeta> inCategory(Category c) {
        List<QuestionMeta> out = new ArrayList<>();
        for (QuestionMeta q : ALL) if (q.category == c) out.add(q);
        return out;
    }
}
