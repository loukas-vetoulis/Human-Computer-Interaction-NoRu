package com.human_computer_interaction.noru.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.human_computer_interaction.noru.HomeActivity;
import com.human_computer_interaction.noru.OnboardingActivity;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.database.entity.User;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);
        if (savedInstanceState == null) {
            showFragment(new LoginFragment(), false);
        }
    }

    public void showFragment(Fragment fragment, boolean addToBackStack) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.authContainer, fragment)
                .commit();
    }

    public void onAuthenticated(User user) {
        PreferenceManager prefs = new PreferenceManager(this);
        prefs.setCurrentUserId(user.id);
        Intent intent;
        if (prefs.isOnboardingComplete(user.id)) {
            intent = new Intent(this, HomeActivity.class);
        } else {
            intent = new Intent(this, OnboardingActivity.class);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
