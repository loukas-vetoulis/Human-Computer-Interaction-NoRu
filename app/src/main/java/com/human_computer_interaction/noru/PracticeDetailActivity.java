package com.human_computer_interaction.noru;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.gamification.Badge;
import com.human_computer_interaction.noru.gamification.BadgeManager;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.model.PracticeType;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.suggestion.LastReflectMemory;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;
import com.human_computer_interaction.noru.util.StressAnalyzer;

import java.util.Locale;
import java.util.Random;

public class PracticeDetailActivity extends AppCompatActivity {

    private static final long BREATH_DURATION_MS = 4000L;
    private static final long FOCUS_DEFAULT_MS = 25 * 60 * 1000L;

    private PracticeData practice;
    private long userId;
    private long sessionDurationMs;

    // Breathe
    private View breathingCircle;
    private TextView tvBreathTimer;
    private TextView tvBreathHint;
    private MaterialButton btnStartStop;
    private ChipGroup chipsBreathe;
    private AnimatorSet breathingAnimator;
    private CountDownTimer breatheTimer;
    private boolean breatheRunning;
    private int breatheMinutes;

    // Focus
    private TextView tvFocusTimer;
    private MaterialButton btnFocusStartPause;
    private ChipGroup chipsFocus;
    private CountDownTimer focusTimer;
    private long focusRemainingMs = FOCUS_DEFAULT_MS;
    private boolean focusRunning;
    private int focusMinutes = 25;

    // Ground
    private static final int[] GROUND_TITLES = {
            R.string.ground_step_see,
            R.string.ground_step_hear,
            R.string.ground_step_touch,
            R.string.ground_step_smell,
            R.string.ground_step_taste
    };
    private int groundStep;
    private TextView tvGroundCount;
    private TextView tvGroundTitle;
    private TextView tvGroundBody;
    private LinearLayout groundDots;
    private MaterialButton btnGroundNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice_detail);

        userId = new PreferenceManager(this).getCurrentUserId();

        String practiceId = getIntent().getStringExtra(HomeActivity.EXTRA_PRACTICE_ID);
        practice = PracticeData.getById(practiceId);
        sessionDurationMs = practice.durationMinutes * 60 * 1000L;

        TextView tvName = findViewById(R.id.tvPracticeName);
        TextView tvMeta = findViewById(R.id.tvPracticeMeta);
        TextView tvDescription = findViewById(R.id.tvPracticeDescription);
        ImageButton btnBack = findViewById(R.id.btnBack);
        FrameLayout contentHost = findViewById(R.id.contentHost);

        tvName.setText(practice.nameRes);
        tvMeta.setText(getString(R.string.min_format, practice.durationMinutes)
                + "  ·  " + getString(practice.levelRes));
        tvDescription.setText(practice.descriptionRes);

        btnBack.setOnClickListener(v -> finish());

        LayoutInflater inflater = LayoutInflater.from(this);
        switch (practice.type) {
            case BREATHE:
                inflater.inflate(R.layout.practice_content_breathe, contentHost, true);
                bindBreathe();
                break;
            case GROUND:
                inflater.inflate(R.layout.practice_content_ground, contentHost, true);
                bindGround();
                break;
            case REFLECT:
                inflater.inflate(R.layout.practice_content_reflect, contentHost, true);
                bindReflect();
                break;
            case FOCUS:
                inflater.inflate(R.layout.practice_content_focus, contentHost, true);
                bindFocus();
                break;
        }
    }

    // -------- Breathe --------

    private void bindBreathe() {
        breathingCircle = findViewById(R.id.breathingCircle);
        tvBreathTimer = findViewById(R.id.tvTimer);
        tvBreathHint = findViewById(R.id.tvBreathingHint);
        btnStartStop = findViewById(R.id.btnStartStop);
        chipsBreathe = findViewById(R.id.chipsDuration);

        int saved = userId == PreferenceManager.NO_USER ? practice.durationMinutes
                : new PreferenceManager(this).getPracticeDurationMin(userId, practice.id, practice.durationMinutes);
        breatheMinutes = saved;
        applyBreatheDuration(saved);
        selectBreatheChip(saved);

        chipsBreathe.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (breatheRunning || checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            int minutes = breatheMinutes;
            if (id == R.id.chipBreathe3) minutes = 3;
            else if (id == R.id.chipBreathe5) minutes = 5;
            else if (id == R.id.chipBreathe10) minutes = 10;
            breatheMinutes = minutes;
            applyBreatheDuration(minutes);
            if (userId != PreferenceManager.NO_USER) {
                new PreferenceManager(this).setPracticeDurationMin(userId, practice.id, minutes);
            }
        });

        btnStartStop.setOnClickListener(v -> {
            if (breatheRunning) stopBreathe();
            else startBreathe();
        });
    }

    private void applyBreatheDuration(int minutes) {
        sessionDurationMs = minutes * 60 * 1000L;
        tvBreathTimer.setText(formatTime(sessionDurationMs));
    }

    private void selectBreatheChip(int minutes) {
        int chipId;
        if (minutes <= 3) chipId = R.id.chipBreathe3;
        else if (minutes <= 5) chipId = R.id.chipBreathe5;
        else chipId = R.id.chipBreathe10;
        ((Chip) chipsBreathe.findViewById(chipId)).setChecked(true);
    }

    private void setBreatheChipsEnabled(boolean enabled) {
        for (int i = 0; i < chipsBreathe.getChildCount(); i++) {
            chipsBreathe.getChildAt(i).setEnabled(enabled);
        }
    }

    private void startBreathe() {
        breatheRunning = true;
        btnStartStop.setText(R.string.stop);
        setBreatheChipsEnabled(false);
        startBreathingAnimation();
        breatheTimer = new CountDownTimer(sessionDurationMs, 250) {
            @Override public void onTick(long ms) { tvBreathTimer.setText(formatTime(ms)); }
            @Override public void onFinish() {
                tvBreathTimer.setText(formatTime(0));
                if (userId != PreferenceManager.NO_USER) {
                    new PreferenceManager(PracticeDetailActivity.this).incrementSessions(userId);
                    BadgeManager.unlock(PracticeDetailActivity.this, userId, Badge.TRIED_BREATHE);
                }
                stopBreathe();
            }
        }.start();
    }

    private void stopBreathe() {
        breatheRunning = false;
        btnStartStop.setText(R.string.start);
        setBreatheChipsEnabled(true);
        if (breatheTimer != null) { breatheTimer.cancel(); breatheTimer = null; }
        if (breathingAnimator != null) { breathingAnimator.cancel(); breathingAnimator = null; }
        breathingCircle.setScaleX(1f);
        breathingCircle.setScaleY(1f);
        tvBreathHint.setText(R.string.breathe_in);
        tvBreathTimer.setText(formatTime(sessionDurationMs));
    }

    private void startBreathingAnimation() {
        ObjectAnimator sx = ObjectAnimator.ofFloat(breathingCircle, "scaleX", 1f, 1.35f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(breathingCircle, "scaleY", 1f, 1.35f);
        sx.setDuration(BREATH_DURATION_MS); sy.setDuration(BREATH_DURATION_MS);
        sx.setRepeatCount(ValueAnimator.INFINITE); sy.setRepeatCount(ValueAnimator.INFINITE);
        sx.setRepeatMode(ValueAnimator.REVERSE); sy.setRepeatMode(ValueAnimator.REVERSE);
        sx.setInterpolator(new AccelerateDecelerateInterpolator());
        sy.setInterpolator(new AccelerateDecelerateInterpolator());
        sx.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            tvBreathHint.setText(f > 1.18f ? R.string.breathe_out : R.string.breathe_in);
        });
        breathingAnimator = new AnimatorSet();
        breathingAnimator.playTogether(sx, sy);
        breathingAnimator.start();
    }

    // -------- Ground (5-4-3-2-1) --------

    private void bindGround() {
        tvGroundCount = findViewById(R.id.tvGroundStepCount);
        tvGroundTitle = findViewById(R.id.tvGroundTitle);
        tvGroundBody = findViewById(R.id.tvGroundBody);
        groundDots = findViewById(R.id.groundDots);
        btnGroundNext = findViewById(R.id.btnGroundNext);

        buildGroundDots();
        groundStep = 0;
        renderGroundStep();

        btnGroundNext.setOnClickListener(v -> {
            if (groundStep < GROUND_TITLES.length - 1) {
                groundStep++;
                renderGroundStep();
            } else if (groundStep == GROUND_TITLES.length - 1) {
                showGroundDone();
                groundStep++;
            } else {
                if (userId != PreferenceManager.NO_USER) {
                    new PreferenceManager(this).incrementSessions(userId);
                    BadgeManager.unlock(this, userId, Badge.TRIED_GROUND);
                }
                finish();
            }
        });
    }

    private void buildGroundDots() {
        groundDots.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < GROUND_TITLES.length; i++) {
            View dot = new View(this);
            int size = (int) (8 * density);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.rightMargin = (int) (8 * density);
            dot.setLayoutParams(lp);
            dot.setBackground(ContextCompat.getDrawable(this, R.drawable.dot_inactive));
            groundDots.addView(dot);
        }
    }

    private void renderGroundStep() {
        tvGroundCount.setText(getString(R.string.ground_progress,
                groundStep + 1, GROUND_TITLES.length));
        tvGroundTitle.setText(GROUND_TITLES[groundStep]);
        tvGroundBody.setText("");
        btnGroundNext.setText(groundStep == GROUND_TITLES.length - 1 ? R.string.finish : R.string.next);
        for (int i = 0; i < groundDots.getChildCount(); i++) {
            View dot = groundDots.getChildAt(i);
            dot.setBackground(ContextCompat.getDrawable(this,
                    i <= groundStep ? R.drawable.dot_active : R.drawable.dot_inactive));
            ViewGroup.LayoutParams lp = dot.getLayoutParams();
            float density = getResources().getDisplayMetrics().density;
            lp.width = (int) ((i <= groundStep ? 22 : 8) * density);
            dot.setLayoutParams(lp);
        }
    }

    private void showGroundDone() {
        tvGroundCount.setText("");
        tvGroundTitle.setText(R.string.ground_done_title);
        tvGroundBody.setText(R.string.ground_done_body);
        btnGroundNext.setText(R.string.finish);
    }

    // -------- Reflect --------

    private static final int[] REFLECT_PROMPTS = {
            R.string.q_mood_1, R.string.q_mood_2, R.string.q_overwhelm_1
    };
    private static final String[] REFLECT_TEXT_PROMPTS = {
            "What is one small win today?",
            "What drained you today?",
            "Name one thing you’re grateful for right now.",
            "What is taking up the most space in your mind?"
    };

    private void bindReflect() {
        TextView tvPrompt = findViewById(R.id.tvReflectPrompt);
        TextInputEditText et = findViewById(R.id.etReflectText);
        MaterialButton btnSave = findViewById(R.id.btnReflectSave);

        String prompt = REFLECT_TEXT_PROMPTS[new Random().nextInt(REFLECT_TEXT_PROMPTS.length)];
        tvPrompt.setText(prompt);

        btnSave.setOnClickListener(v -> {
            String text = et.getText() == null ? "" : et.getText().toString().trim();
            if (text.isEmpty()) { finish(); return; }
            int stress = StressAnalyzer.analyze(text);
            LastReflectMemory.put(userId, stress);

            Runnable afterSave = () -> {
                if (userId != PreferenceManager.NO_USER) {
                    PreferenceManager pm = new PreferenceManager(this);
                    pm.incrementSessions(userId);
                    pm.setFirstJournalDateIfAbsent(userId, DateKey.today());
                    BadgeManager.unlock(this, userId, Badge.TRIED_REFLECT);
                    BadgeManager.unlock(this, userId, Badge.FIRST_REFLECTION);
                }
                finish();
            };

            PreferenceManager prefs = new PreferenceManager(this);
            boolean savingEnabled = userId != PreferenceManager.NO_USER
                    && new JournalPrivacy(prefs).isSavingEnabled(userId);
            if (!savingEnabled) {
                afterSave.run();
                return;
            }

            JournalEntry entry = new JournalEntry();
            entry.userId = userId;
            entry.timestamp = System.currentTimeMillis();
            entry.text = prompt + "\n\n" + text;
            entry.detectedStressLevel = stress;
            DatabaseExecutor.run(() -> {
                AppDatabase.getInstance(getApplicationContext()).journalDao().insert(entry);
                DatabaseExecutor.runOnMainThread(afterSave);
            });
        });
    }

    // -------- Focus (Pomodoro) --------

    private void bindFocus() {
        tvFocusTimer = findViewById(R.id.tvFocusTimer);
        btnFocusStartPause = findViewById(R.id.btnFocusStartPause);
        MaterialButton btnReset = findViewById(R.id.btnFocusReset);
        chipsFocus = findViewById(R.id.chipsFocus);

        int saved = userId == PreferenceManager.NO_USER ? 25
                : new PreferenceManager(this).getPracticeDurationMin(userId, practice.id, 25);
        focusMinutes = saved;
        focusRemainingMs = focusMinutes * 60 * 1000L;
        renderFocusTime();
        selectFocusChip(saved);

        chipsFocus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (focusRunning || checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            int minutes = focusMinutes;
            if (id == R.id.chipFocus15) minutes = 15;
            else if (id == R.id.chipFocus25) minutes = 25;
            else if (id == R.id.chipFocus45) minutes = 45;
            focusMinutes = minutes;
            focusRemainingMs = minutes * 60 * 1000L;
            renderFocusTime();
            if (userId != PreferenceManager.NO_USER) {
                new PreferenceManager(this).setPracticeDurationMin(userId, practice.id, minutes);
            }
        });

        btnFocusStartPause.setOnClickListener(v -> {
            if (focusRunning) pauseFocus();
            else startFocus();
        });
        btnReset.setOnClickListener(v -> resetFocus());
    }

    private void selectFocusChip(int minutes) {
        int chipId;
        if (minutes <= 15) chipId = R.id.chipFocus15;
        else if (minutes <= 25) chipId = R.id.chipFocus25;
        else chipId = R.id.chipFocus45;
        ((Chip) chipsFocus.findViewById(chipId)).setChecked(true);
    }

    private void setFocusChipsEnabled(boolean enabled) {
        for (int i = 0; i < chipsFocus.getChildCount(); i++) {
            chipsFocus.getChildAt(i).setEnabled(enabled);
        }
    }

    private void startFocus() {
        focusRunning = true;
        btnFocusStartPause.setText(R.string.focus_pause);
        setFocusChipsEnabled(false);
        focusTimer = new CountDownTimer(focusRemainingMs, 500) {
            @Override public void onTick(long ms) { focusRemainingMs = ms; renderFocusTime(); }
            @Override public void onFinish() {
                focusRemainingMs = 0; renderFocusTime();
                if (userId != PreferenceManager.NO_USER) {
                    new PreferenceManager(PracticeDetailActivity.this).incrementSessions(userId);
                    BadgeManager.unlock(PracticeDetailActivity.this, userId, Badge.TRIED_FOCUS);
                }
                focusRunning = false;
                btnFocusStartPause.setText(R.string.start);
                setFocusChipsEnabled(true);
            }
        }.start();
    }

    private void pauseFocus() {
        focusRunning = false;
        btnFocusStartPause.setText(R.string.focus_resume);
        setFocusChipsEnabled(true);
        if (focusTimer != null) { focusTimer.cancel(); focusTimer = null; }
    }

    private void resetFocus() {
        if (focusTimer != null) { focusTimer.cancel(); focusTimer = null; }
        focusRunning = false;
        focusRemainingMs = focusMinutes * 60 * 1000L;
        btnFocusStartPause.setText(R.string.start);
        setFocusChipsEnabled(true);
        renderFocusTime();
    }

    private void renderFocusTime() {
        tvFocusTimer.setText(formatTime(focusRemainingMs));
    }

    // -------- helpers --------

    private String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (breatheTimer != null) breatheTimer.cancel();
        if (breathingAnimator != null) breathingAnimator.cancel();
        if (focusTimer != null) focusTimer.cancel();
    }
}
