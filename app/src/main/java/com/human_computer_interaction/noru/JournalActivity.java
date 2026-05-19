package com.human_computer_interaction.noru;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.gamification.Badge;
import com.human_computer_interaction.noru.gamification.BadgeManager;
import com.human_computer_interaction.noru.mood.MoodBand;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.suggestion.LastReflectMemory;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.DateKey;
import com.human_computer_interaction.noru.util.PreferenceManager;
import com.human_computer_interaction.noru.util.StressAnalyzer;
import com.human_computer_interaction.noru.util.Transitions;

import java.util.ArrayList;
import java.util.Locale;

public class JournalActivity extends AppCompatActivity {

    public static final String EXTRA_JUST_CHECKED_IN = "just_checked_in";

    private TextInputEditText etJournalText;
    private FloatingActionButton fabSpeech;
    private MaterialButton btnSave;

    private final ActivityResultLauncher<Intent> speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                ArrayList<String> matches = result.getData()
                        .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches == null || matches.isEmpty()) return;
                String spoken = matches.get(0);
                String current = etJournalText.getText() == null ? "" : etJournalText.getText().toString();
                String combined = TextUtils.isEmpty(current) ? spoken : current + " " + spoken;
                etJournalText.setText(combined);
                etJournalText.setSelection(combined.length());
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);

        etJournalText = findViewById(R.id.etJournalText);
        fabSpeech = findViewById(R.id.fabSpeech);
        btnSave = findViewById(R.id.btnSave);
        TextView tvSkip = findViewById(R.id.tvSkip);

        fabSpeech.setOnClickListener(v -> startSpeechRecognition());
        btnSave.setOnClickListener(v -> saveJournal());
        tvSkip.setOnClickListener(v -> goToHome());
    }

    private void startSpeechRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.speech_to_text));
        try {
            speechLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.speech_not_available, Toast.LENGTH_SHORT).show();
        }
    }

    private void saveJournal() {
        String text = etJournalText.getText() == null ? "" : etJournalText.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            goToHome();
            return;
        }

        int stressLevel = StressAnalyzer.analyze(text);
        long userId = new PreferenceManager(this).getCurrentUserId();
        LastReflectMemory.put(userId, stressLevel);

        MoodBand band = MoodBand.fromJournalLevel(stressLevel);
        Toast.makeText(this, getString(R.string.mood_sensed_format, getString(band.labelRes)),
                Toast.LENGTH_SHORT).show();

        boolean savingEnabled = userId != PreferenceManager.NO_USER
                && new JournalPrivacy(new PreferenceManager(this)).isSavingEnabled(userId);
        if (!savingEnabled) {
            goToHome();
            return;
        }

        JournalEntry entry = new JournalEntry();
        entry.userId = userId;
        entry.timestamp = System.currentTimeMillis();
        entry.text = text;
        entry.detectedStressLevel = stressLevel;

        DatabaseExecutor.run(() -> {
            AppDatabase.getInstance(getApplicationContext()).journalDao().insert(entry);
            DatabaseExecutor.runOnMainThread(() -> {
                new PreferenceManager(this).setFirstJournalDateIfAbsent(userId, DateKey.today());
                BadgeManager.unlock(this, userId, Badge.FIRST_REFLECTION);
                goToHome();
            });
        });
    }

    private void goToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        boolean justCheckedIn = getIntent() != null
                && getIntent().getBooleanExtra(EXTRA_JUST_CHECKED_IN, false);
        if (justCheckedIn) {
            intent.putExtra(HomeActivity.EXTRA_JUST_CHECKED_IN, true);
        }
        startActivity(intent);
        Transitions.applyFade(this);
        finish();
    }
}
