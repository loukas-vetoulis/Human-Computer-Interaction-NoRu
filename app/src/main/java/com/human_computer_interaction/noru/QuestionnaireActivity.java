package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import org.json.JSONArray;

public class QuestionnaireActivity extends AppCompatActivity {

    private static final int[] QUESTIONS = {
            R.string.q1, R.string.q2, R.string.q3, R.string.q4, R.string.q5
    };
    private static final int TOTAL_STEPS = 5;

    private int currentStep = 0;
    private final int[] answers = new int[TOTAL_STEPS];

    private TextView tvProgress;
    private TextView tvQuestion;
    private ProgressBar progressBar;
    private RadioGroup radioGroup;
    private MaterialButton btnContinue;
    private RadioButton[] options;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire);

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

        for (int i = 0; i < answers.length; i++) {
            answers[i] = -1;
        }

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> btnContinue.setEnabled(checkedId != -1));

        btnContinue.setOnClickListener(v -> onContinueClicked());
        btnBack.setOnClickListener(v -> onBackClicked());
        tvSkip.setOnClickListener(v -> goToJournal(false));

        showQuestion(0);
    }

    private void showQuestion(int step) {
        currentStep = step;
        tvProgress.setText(getString(R.string.step_format, step + 1, TOTAL_STEPS));
        progressBar.setProgress(step + 1);
        tvQuestion.setText(QUESTIONS[step]);
        radioGroup.clearCheck();
        btnContinue.setEnabled(false);

        if (answers[step] >= 0 && answers[step] < options.length) {
            options[answers[step]].setChecked(true);
        }

        btnContinue.setText(step == TOTAL_STEPS - 1 ? R.string.finish : R.string.continue_btn);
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

        if (currentStep < TOTAL_STEPS - 1) {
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
        JSONArray jsonArray = new JSONArray();
        int total = 0;
        for (int a : answers) {
            jsonArray.put(a);
            total += a;
        }
        QuestionnaireSession session = new QuestionnaireSession();
        session.timestamp = System.currentTimeMillis();
        session.answersJson = jsonArray.toString();
        session.totalStressScore = total;

        DatabaseExecutor.run(() -> {
            AppDatabase.getInstance(getApplicationContext()).questionnaireDao().insert(session);
            DatabaseExecutor.runOnMainThread(() -> goToJournal(true));
        });
    }

    private void goToJournal(boolean markComplete) {
        if (markComplete) {
            new PreferenceManager(this).setQuestionnaireComplete(true);
        }
        startActivity(new Intent(this, JournalActivity.class));
        finish();
    }
}
