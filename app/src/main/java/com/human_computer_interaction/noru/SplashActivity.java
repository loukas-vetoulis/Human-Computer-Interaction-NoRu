package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.human_computer_interaction.noru.auth.AuthActivity;
import com.human_computer_interaction.noru.auth.AuthRepository;
import com.human_computer_interaction.noru.database.entity.User;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::route, SPLASH_DELAY_MS);
    }

    private void route() {
        PreferenceManager prefs = new PreferenceManager(this);
        long userId = prefs.getCurrentUserId();
        if (userId == PreferenceManager.NO_USER) {
            launch(new Intent(this, AuthActivity.class));
            return;
        }
        AuthRepository repo = new AuthRepository(this);
        DatabaseExecutor.run(() -> {
            User user = repo.findById(userId);
            DatabaseExecutor.runOnMainThread(() -> {
                if (user == null) {
                    prefs.clearSession();
                    launch(new Intent(this, AuthActivity.class));
                    return;
                }
                if (!prefs.isOnboardingComplete(user.id)) {
                    launch(new Intent(this, OnboardingActivity.class));
                    return;
                }
                String today = DateKey.today();
                if (!today.equals(prefs.getLastCheckInDate(user.id))) {
                    launch(new Intent(this, QuestionnaireActivity.class));
                } else {
                    launch(new Intent(this, HomeActivity.class));
                }
            });
        });
    }

    private void launch(Intent intent) {
        startActivity(intent);
        finish();
    }
}
