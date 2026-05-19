package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.human_computer_interaction.noru.fragment.HistoryFragment;
import com.human_computer_interaction.noru.fragment.HomeFragment;
import com.human_computer_interaction.noru.fragment.PracticesFragment;
import com.human_computer_interaction.noru.fragment.ProfileFragment;

public class HomeActivity extends AppCompatActivity {

    public static final String EXTRA_PRACTICE_ID = "practice_id";
    public static final String EXTRA_JUST_CHECKED_IN = "just_checked_in";

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bottomNav = findViewById(R.id.bottomNav);

        if (savedInstanceState == null) {
            boolean justCheckedIn = getIntent() != null
                    && getIntent().getBooleanExtra(EXTRA_JUST_CHECKED_IN, false);
            HomeFragment home = new HomeFragment();
            if (justCheckedIn) {
                Bundle args = new Bundle();
                args.putBoolean(EXTRA_JUST_CHECKED_IN, true);
                home.setArguments(args);
            }
            replaceFragment(home);
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment;
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_practices) {
                fragment = new PracticesFragment();
            } else if (id == R.id.nav_history) {
                fragment = new HistoryFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            } else {
                return false;
            }
            replaceFragment(fragment);
            return true;
        });
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    public void selectTab(int menuItemId) {
        if (bottomNav != null) bottomNav.setSelectedItemId(menuItemId);
    }

    public static Intent practiceDetailIntent(android.content.Context context, String practiceId) {
        Intent intent = new Intent(context, PracticeDetailActivity.class);
        intent.putExtra(EXTRA_PRACTICE_ID, practiceId);
        return intent;
    }
}
