package com.human_computer_interaction.noru.util;

import android.app.Activity;

import com.human_computer_interaction.noru.R;

public final class Transitions {

    private Transitions() {
    }

    public static void applyFade(Activity activity) {
        if (activity == null) return;
        activity.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
