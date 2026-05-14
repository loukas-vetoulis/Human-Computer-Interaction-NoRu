package com.human_computer_interaction.noru;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Locale;

public class PracticeDetailActivity extends AppCompatActivity {

    private static final long BREATH_DURATION_MS = 4000L;

    private View breathingCircle;
    private TextView tvTimer;
    private TextView tvBreathingHint;
    private MaterialButton btnStartStop;

    private PracticeData practice;
    private long totalDurationMs;
    private AnimatorSet breathingAnimator;
    private CountDownTimer countDownTimer;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_practice_detail);

        String practiceId = getIntent().getStringExtra(HomeActivity.EXTRA_PRACTICE_ID);
        practice = PracticeData.getById(practiceId);
        totalDurationMs = practice.durationMinutes * 60 * 1000L;

        TextView tvName = findViewById(R.id.tvPracticeName);
        TextView tvMeta = findViewById(R.id.tvPracticeMeta);
        TextView tvDescription = findViewById(R.id.tvPracticeDescription);
        breathingCircle = findViewById(R.id.breathingCircle);
        tvTimer = findViewById(R.id.tvTimer);
        tvBreathingHint = findViewById(R.id.tvBreathingHint);
        btnStartStop = findViewById(R.id.btnStartStop);
        ImageButton btnBack = findViewById(R.id.btnBack);

        tvName.setText(practice.nameRes);
        tvMeta.setText(getString(R.string.min_format, practice.durationMinutes)
                + "  ·  " + getString(practice.levelRes));
        tvDescription.setText(practice.descriptionRes);
        tvTimer.setText(formatTime(totalDurationMs));

        btnBack.setOnClickListener(v -> finish());
        btnStartStop.setOnClickListener(v -> {
            if (isRunning) {
                stopPractice();
            } else {
                startPractice();
            }
        });
    }

    private void startPractice() {
        isRunning = true;
        btnStartStop.setText(R.string.stop);
        startBreathingAnimation();

        countDownTimer = new CountDownTimer(totalDurationMs, 250) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText(formatTime(millisUntilFinished));
            }

            @Override
            public void onFinish() {
                tvTimer.setText(formatTime(0));
                new PreferenceManager(PracticeDetailActivity.this).incrementSessions();
                stopPractice();
            }
        }.start();
    }

    private void stopPractice() {
        isRunning = false;
        btnStartStop.setText(R.string.start);
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        if (breathingAnimator != null) {
            breathingAnimator.cancel();
            breathingAnimator = null;
        }
        breathingCircle.setScaleX(1f);
        breathingCircle.setScaleY(1f);
        tvBreathingHint.setText(R.string.breathe_in);
        tvTimer.setText(formatTime(totalDurationMs));
    }

    private void startBreathingAnimation() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(breathingCircle, "scaleX", 1f, 1.35f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(breathingCircle, "scaleY", 1f, 1.35f);
        scaleX.setDuration(BREATH_DURATION_MS);
        scaleY.setDuration(BREATH_DURATION_MS);
        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        scaleX.setRepeatMode(ValueAnimator.REVERSE);
        scaleY.setRepeatMode(ValueAnimator.REVERSE);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());

        scaleX.addUpdateListener(animation -> {
            float fraction = (float) animation.getAnimatedValue();
            tvBreathingHint.setText(fraction > 1.18f ? R.string.breathe_out : R.string.breathe_in);
        });

        breathingAnimator = new AnimatorSet();
        breathingAnimator.playTogether(scaleX, scaleY);
        breathingAnimator.start();
    }

    private String formatTime(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        if (breathingAnimator != null) breathingAnimator.cancel();
    }
}
