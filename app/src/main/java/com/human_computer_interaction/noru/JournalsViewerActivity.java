package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.adapter.JournalEntryAdapter;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.dao.JournalDao;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.privacy.JournalUnlockSession;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.List;

public class JournalsViewerActivity extends AppCompatActivity {

    public static final String EXTRA_ARCHIVED = "archived";

    private long userId;
    private boolean archivedMode;
    private boolean unlocked;
    private MaterialCardView cardJournalLock;
    private TextInputEditText etJournalPin;
    private TextView tvJournalPinError;
    private RecyclerView rvJournals;
    private TextView tvEmpty;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journals_viewer);

        archivedMode = getIntent() != null && getIntent().getBooleanExtra(EXTRA_ARCHIVED, false);
        userId = new PreferenceManager(this).getCurrentUserId();

        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvTitle = findViewById(R.id.tvTitle);
        cardJournalLock = findViewById(R.id.cardJournalLock);
        etJournalPin = findViewById(R.id.etJournalPin);
        tvJournalPinError = findViewById(R.id.tvJournalPinError);
        MaterialButton btnJournalUnlock = findViewById(R.id.btnJournalUnlock);
        rvJournals = findViewById(R.id.rvJournals);
        tvEmpty = findViewById(R.id.tvEmpty);

        tvTitle.setText(archivedMode ? R.string.archived_journals_title : R.string.my_journals_title);
        btnBack.setOnClickListener(v -> finish());
        rvJournals.setLayoutManager(new LinearLayoutManager(this));

        btnJournalUnlock.setOnClickListener(v -> tryUnlock());
        etJournalPin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                tvJournalPinError.setVisibility(View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        renderLockState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isLocked()) loadEntries();
    }

    private boolean isLocked() {
        if (unlocked || JournalUnlockSession.isUnlocked(userId)) return false;
        JournalPrivacy privacy = new JournalPrivacy(new PreferenceManager(this));
        return privacy.hasPin(userId);
    }

    private void renderLockState() {
        if (isLocked()) {
            cardJournalLock.setVisibility(View.VISIBLE);
            rvJournals.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.GONE);
        } else {
            cardJournalLock.setVisibility(View.GONE);
            loadEntries();
        }
    }

    private void tryUnlock() {
        String pin = etJournalPin.getText() == null ? "" : etJournalPin.getText().toString().trim();
        if (pin.isEmpty()) return;
        JournalPrivacy privacy = new JournalPrivacy(new PreferenceManager(this));
        if (privacy.verifyPin(userId, pin)) {
            unlocked = true;
            JournalUnlockSession.unlock(userId);
            etJournalPin.setText("");
            tvJournalPinError.setVisibility(View.GONE);
            renderLockState();
        } else {
            tvJournalPinError.setVisibility(View.VISIBLE);
        }
    }

    private void loadEntries() {
        DatabaseExecutor.run(() -> {
            JournalDao dao = AppDatabase.getInstance(getApplicationContext()).journalDao();
            List<JournalEntry> entries = archivedMode
                    ? dao.getArchivedEntriesForUser(userId)
                    : dao.getActiveEntriesForUser(userId);
            DatabaseExecutor.runOnMainThread(() -> showEntries(entries));
        });
    }

    private void showEntries(List<JournalEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(archivedMode ? R.string.archived_empty : R.string.no_journals_yet);
            rvJournals.setVisibility(View.GONE);
            return;
        }
        tvEmpty.setVisibility(View.GONE);
        rvJournals.setVisibility(View.VISIBLE);
        JournalEntryAdapter adapter = new JournalEntryAdapter(entries,
                new JournalEntryAdapter.OnEntryAction() {
                    @Override public void onArchive(JournalEntry entry) {
                        toggleArchive(entry, true);
                    }
                    @Override public void onRestore(JournalEntry entry) {
                        toggleArchive(entry, false);
                    }
                }, archivedMode);
        adapter.setOnEntryClick(entry -> {
            Intent intent = new Intent(this, JournalDetailActivity.class);
            intent.putExtra(JournalDetailActivity.EXTRA_JOURNAL_ID, entry.id);
            startActivity(intent);
        });
        rvJournals.setAdapter(adapter);
    }

    private void toggleArchive(JournalEntry entry, boolean archive) {
        DatabaseExecutor.run(() -> {
            AppDatabase.getInstance(getApplicationContext()).journalDao()
                    .setArchived(entry.id, archive);
            DatabaseExecutor.runOnMainThread(() -> {
                Toast.makeText(this,
                        archive ? R.string.journal_archived_toast : R.string.journal_restored_toast,
                        Toast.LENGTH_SHORT).show();
                loadEntries();
            });
        });
    }
}
