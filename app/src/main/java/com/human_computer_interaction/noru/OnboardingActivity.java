package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.adapter.OnboardingPagerAdapter;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private MaterialButton btnGetStarted;
    private ImageView[] dots;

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
                btnGetStarted.setText(position == 2 ? R.string.get_started : R.string.next);
            }
        });

        btnGetStarted.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current < 2) {
                viewPager.setCurrentItem(current + 1, true);
            } else {
                new PreferenceManager(this).setOnboardingComplete(true);
                startActivity(new Intent(this, QuestionnaireActivity.class));
                finish();
            }
        });

        updateDots(0);
    }

    private void updateDots(int currentPage) {
        for (int i = 0; i < dots.length; i++) {
            dots[i].setImageResource(i == currentPage ? R.drawable.dot_active : R.drawable.dot_inactive);
        }
    }
}
