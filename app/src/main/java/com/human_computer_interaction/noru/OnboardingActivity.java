package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.adapter.OnboardingPagerAdapter;
import com.human_computer_interaction.noru.util.PreferenceManager;
import com.human_computer_interaction.noru.util.Transitions;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private MaterialButton btnGetStarted;
    private ImageView[] dots;
    private final int lastPage = OnboardingPagerAdapter.PAGE_COUNT - 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        btnGetStarted = findViewById(R.id.btnGetStarted);
        dots = new ImageView[]{
                findViewById(R.id.dot1),
                findViewById(R.id.dot2),
                findViewById(R.id.dot3)
        };

        viewPager.setAdapter(new OnboardingPagerAdapter());
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
                btnGetStarted.setText(position == lastPage ? R.string.get_started : R.string.next);
            }
        });

        btnGetStarted.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < lastPage) {
                viewPager.setCurrentItem(current + 1, true);
            } else {
                PreferenceManager prefs = new PreferenceManager(this);
                long userId = prefs.getCurrentUserId();
                if (userId != PreferenceManager.NO_USER) {
                    prefs.setOnboardingComplete(userId, true);
                }
                startActivity(new Intent(this, QuestionnaireActivity.class));
                Transitions.applyFade(this);
                finish();
            }
        });

        updateDots(0);
    }

    private void updateDots(int currentPage) {
        for (int i = 0; i < dots.length; i++) {
            dots[i].setImageResource(i == currentPage ? R.drawable.dot_active : R.drawable.dot_inactive);
            int widthDp = i == currentPage ? 22 : 6;
            int px = (int) (widthDp * getResources().getDisplayMetrics().density);
            dots[i].getLayoutParams().width = px;
            dots[i].requestLayout();
        }
    }
}
