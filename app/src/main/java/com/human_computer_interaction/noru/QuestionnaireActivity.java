package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.questionnaire.Category;
import com.human_computer_interaction.noru.questionnaire.QuestionMeta;
import com.human_computer_interaction.noru.questionnaire.QuestionSelector;
import com.human_computer_interaction.noru.suggestion.UserStressProfile;
import com.human_computer_interaction.noru.gamification.Badge;
import com.human_computer_interaction.noru.gamification.BadgeManager;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;
import com.human_computer_interaction.noru.util.Transitions;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionnaireActivity extends AppCompatActivity {

    private List<QuestionMeta> questions;
    private int currentStep = 0;
    private int[] answers;

    private TextView tvProgress;
    private TextView tvQuestion;
    private ProgressBar progressBar;
    private RadioGroup radioGroup;
    private MaterialButton btnContinue;
    private RadioButton[] options;

    private long userId;
    private boolean advancing;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final long AUTO_ADVANCE_DELAY_MS = 220L;

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire);

        PreferenceManager prefs = new PreferenceManager(this);
        userId = prefs.getCurrentUserId();
        if (userId == PreferenceManager.NO_USER) {
            finish();
            return;
        }

        tvProgress = findViewById(R.id.tvProgressLabel);
        tvQuestion = findViewById(R.id.tvQuestion);
        progressBar = findViewById(R.id.progressBar);
        radioGroup = findViewById(R.id.radioGroup);
        btnContinue = findViewById(R.id.btnContinue);
        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvSkip = findViewById(R.id.tvSkip);

        options = new RadioButton[]{
                findViewById(R.id.option0),
                findViewById(R.id.option1),
                findViewById(R.id.option2),
                findViewById(R.id.option3)
        };

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (advancing) return;
            int selected = getSelectedIndex();
            if (selected < 0) return;
            answers[currentStep] = selected;

            boolean isLast = currentStep == questions.size() - 1;
            if (isLast) {
                btnContinue.setVisibility(View.VISIBLE);
                btnContinue.setEnabled(true);
                btnContinue.setAlpha(1f);
            } else {
                advancing = true;
                handler.postDelayed(() -> {
                    advancing = false;
                    showQuestion(currentStep + 1);
                }, AUTO_ADVANCE_DELAY_MS);
            }
        });

        btnContinue.setOnClickListener(v -> onContinueClicked());
        btnBack.setOnClickListener(v -> onBackClicked());
        tvSkip.setOnClickListener(v -> goToJournal(false));

        DatabaseExecutor.run(() -> {
            UserStressProfile profile = UserStressProfile.load(prefs, userId);
            List<QuestionnaireSession> recent = AppDatabase.getInstance(getApplicationContext())
                    .questionnaireDao().getRecentSessionsForUser(userId, 2);
            List<QuestionMeta> picked = QuestionSelector.pickFive(profile, recent);
            DatabaseExecutor.runOnMainThread(() -> {
                questions = picked;
                answers = new int[questions.size()];
                for (int i = 0; i < answers.length; i++) answers[i] = -1;
                progressBar.setMax(questions.size());
                showQuestion(0);
            });
        });
    }

    private void showQuestion(int step) {
        currentStep = step;
        advancing = true;
        tvProgress.setText(getString(R.string.step_format, step + 1, questions.size()));
        progressBar.setProgress(step + 1);
        tvQuestion.setText(questions.get(step).stringRes);
        radioGroup.clearCheck();

        boolean isLast = step == questions.size() - 1;
        btnContinue.setText(R.string.finish);
        if (isLast) {
            boolean hasAnswer = answers[step] >= 0 && answers[step] < options.length;
            btnContinue.setVisibility(View.VISIBLE);
            btnContinue.setEnabled(hasAnswer);
            btnContinue.setAlpha(hasAnswer ? 1f : 0.4f);
        } else {
            btnContinue.setVisibility(View.INVISIBLE);
        }

        if (answers[step] >= 0 && answers[step] < options.length) {
            options[answers[step]].setChecked(true);
        }
        advancing = false;
    }

    private int getSelectedIndex() {
        for (int i = 0; i < options.length; i++) {
            if (options[i].isChecked()) return i;
        }
        return -1;
    }

    private void onContinueClicked() {
        int selected = getSelectedIndex();
        if (selected < 0) return;
        answers[currentStep] = selected;

        if (currentStep < questions.size() - 1) {
            showQuestion(currentStep + 1);
        } else {
            saveAndProceed();
        }
    }

    private void onBackClicked() {
        if (currentStep > 0) {
            showQuestion(currentStep - 1);
        } else {
            finish();
        }
    }

    private void saveAndProceed() {
        JSONArray answerArray = new JSONArray();
        JSONArray idArray = new JSONArray();
        Map<Category, Integer> categorySum = new EnumMap<>(Category.class);
        Map<Category, Integer> categoryCount = new EnumMap<>(Category.class);
        int total = 0;
        for (int i = 0; i < answers.length; i++) {
            int raw = answers[i];
            QuestionMeta q = questions.get(i);
            int contrib = q.reverseScored ? (3 - raw) : raw;
            answerArray.put(raw);
            idArray.put(q.id);
            total += contrib;
            Integer s = categorySum.get(q.category);
            categorySum.put(q.category, (s == null ? 0 : s) + contrib);
            Integer c = categoryCount.get(q.category);
            categoryCount.put(q.category, (c == null ? 0 : c) + 1);
        }

        Map<Category, Double> avgs = new HashMap<>();
        for (Category c : categorySum.keySet()) {
            int sum = categorySum.get(c);
            int n = categoryCount.get(c);
            avgs.put(c, n == 0 ? 0.0 : ((double) sum) / n);
        }

        QuestionnaireSession session = new QuestionnaireSession();
        session.userId = userId;
        session.timestamp = System.currentTimeMillis();
        session.answersJson = answerArray.toString();
        session.questionIdsJson = idArray.toString();
        session.totalStressScore = total;

        PreferenceManager prefs = new PreferenceManager(this);
        UserStressProfile profile = UserStressProfile.load(prefs, userId);
        profile.blendIn(avgs, 0.75);
        profile.save(prefs, userId);

        DatabaseExecutor.run(() -> {
            AppDatabase.getInstance(getApplicationContext()).questionnaireDao().insert(session);
            DatabaseExecutor.runOnMainThread(this::onCheckInSaved);
        });
    }

    private void onCheckInSaved() {
        PreferenceManager prefs = new PreferenceManager(this);
        prefs.setQuestionnaireComplete(userId, true);

        String today = DateKey.today();
        String lastStreakDate = prefs.getStreakLastDate(userId);
        int streak = prefs.getStreakCount(userId);
        if (today.equals(lastStreakDate)) {
            // already counted today
        } else if (DateKey.yesterday().equals(lastStreakDate)) {
            streak = streak + 1;
        } else {
            streak = 1;
        }
        prefs.setStreakCount(userId, streak);
        prefs.setStreakLastDate(userId, today);
        prefs.setLastCheckInDate(userId, today);

        BadgeManager.unlock(this, userId, Badge.FIRST_CHECKIN);
        if (streak >= 3) BadgeManager.unlock(this, userId, Badge.STREAK_3);
        if (streak >= 7) BadgeManager.unlock(this, userId, Badge.STREAK_7);
        if (streak >= 14) BadgeManager.unlock(this, userId, Badge.STREAK_14);

        Intent intent = new Intent(this, JournalActivity.class);
        intent.putExtra(JournalActivity.EXTRA_JUST_CHECKED_IN, true);
        startActivity(intent);
        Transitions.applyFade(this);
        finish();
    }

    private void goToJournal(boolean markComplete) {
        if (markComplete) {
            new PreferenceManager(this).setQuestionnaireComplete(userId, true);
        }
        startActivity(new Intent(this, JournalActivity.class));
        Transitions.applyFade(this);
        finish();
    }
}
