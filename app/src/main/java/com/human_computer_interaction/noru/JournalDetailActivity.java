package com.human_computer_interaction.noru;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.mood.MoodBand;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.privacy.JournalUnlockSession;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JournalDetailActivity extends AppCompatActivity {

    public static final String EXTRA_JOURNAL_ID = "journal_id";

    private long userId;
    private long journalId;
    private JournalEntry entry;
    private MaterialCardView cardLock;
    private LinearLayout contentBox;
    private TextInputEditText etPin;
    private TextView tvPinError;
    private TextView tvDate;
    private TextView tvMood;
    private TextView tvText;
    private MaterialButton btnArchive;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal_detail);

        userId = new PreferenceManager(this).getCurrentUserId();
        journalId = getIntent() != null ? getIntent().getLongExtra(EXTRA_JOURNAL_ID, -1L) : -1L;

        ImageButton btnBack = findViewById(R.id.btnBack);
        cardLock = findViewById(R.id.cardJournalLock);
        contentBox = findViewById(R.id.contentBox);
        etPin = findViewById(R.id.etJournalPin);
        tvPinError = findViewById(R.id.tvJournalPinError);
        MaterialButton btnUnlock = findViewById(R.id.btnJournalUnlock);
        tvDate = findViewById(R.id.tvEntryDate);
        tvMood = findViewById(R.id.tvEntryMood);
        tvText = findViewById(R.id.tvEntryText);
        btnArchive = findViewById(R.id.btnEntryArchive);

        btnBack.setOnClickListener(v -> finish());
        btnUnlock.setOnClickListener(v -> tryUnlock());
        etPin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                tvPinError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        renderLockState();
    }

    private boolean isLocked() {
        if (JournalUnlockSession.isUnlocked(userId)) return false;
        return new JournalPrivacy(new PreferenceManager(this)).hasPin(userId);
    }

    private void renderLockState() {
        if (isLocked()) {
            cardLock.setVisibility(View.VISIBLE);
            contentBox.setVisibility(View.GONE);
        } else {
            cardLock.setVisibility(View.GONE);
            contentBox.setVisibility(View.VISIBLE);
            loadEntry();
        }
    }

    private void tryUnlock() {
        String pin = etPin.getText() == null ? "" : etPin.getText().toString().trim();
        if (pin.isEmpty()) return;
        JournalPrivacy privacy = new JournalPrivacy(new PreferenceManager(this));
        if (privacy.verifyPin(userId, pin)) {
            JournalUnlockSession.unlock(userId);
            etPin.setText("");
            renderLockState();
        } else {
            tvPinError.setVisibility(View.VISIBLE);
        }
    }

    private void loadEntry() {
        DatabaseExecutor.run(() -> {
            entry = AppDatabase.getInstance(getApplicationContext()).journalDao()
                    .getEntryById(journalId);
            DatabaseExecutor.runOnMainThread(this::renderEntry);
        });
    }

    private void renderEntry() {
        if (entry == null) {
            finish();
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("EEEE, MMM d, yyyy · HH:mm", Locale.getDefault());
        tvDate.setText(fmt.format(new Date(entry.timestamp)));
        MoodBand band = MoodBand.fromJournalLevel(entry.detectedStressLevel);
        tvMood.setText(band.labelRes);
        tvText.setText(entry.text);
        btnArchive.setText(entry.archived ? R.string.journal_action_restore : R.string.journal_action_archive);
        btnArchive.setOnClickListener(v -> toggleArchive());
    }

    private void toggleArchive() {
        if (entry == null) return;
        boolean newArchived = !entry.archived;
        DatabaseExecutor.run(() -> {
            AppDatabase.getInstance(getApplicationContext()).journalDao()
                    .setArchived(entry.id, newArchived);
            DatabaseExecutor.runOnMainThread(() -> {
                Toast.makeText(this,
                        newArchived ? R.string.journal_archived_toast : R.string.journal_restored_toast,
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
