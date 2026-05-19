package com.human_computer_interaction.noru;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.privacy.PinSetupSheet;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class SettingsActivity extends AppCompatActivity {

    private long userId;
    private JournalPrivacy privacy;
    private TextView tvPinStatus;
    private MaterialButton btnSetPin;
    private MaterialButton btnRemovePin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        PreferenceManager prefs = new PreferenceManager(this);
        userId = prefs.getCurrentUserId();
        privacy = new JournalPrivacy(prefs);

        ImageButton btnBack = findViewById(R.id.btnBack);
        SwitchMaterial switchSaveJournal = findViewById(R.id.switchSaveJournal);
        tvPinStatus = findViewById(R.id.tvPinStatus);
        btnSetPin = findViewById(R.id.btnSetPin);
        btnRemovePin = findViewById(R.id.btnRemovePin);

        btnBack.setOnClickListener(v -> finish());

        switchSaveJournal.setChecked(privacy.isSavingEnabled(userId));
        switchSaveJournal.setOnCheckedChangeListener((b, checked) -> {
            privacy.setSavingEnabled(userId, checked);
            Toast.makeText(this,
                    checked ? R.string.settings_save_on_toast : R.string.settings_save_off_toast,
                    Toast.LENGTH_SHORT).show();
        });

        renderPinState();
        btnSetPin.setOnClickListener(v -> showPinSetupDialog());
        btnRemovePin.setOnClickListener(v -> confirmRemovePin());

        MaterialButton btnViewJournals = findViewById(R.id.btnViewJournals);
        MaterialButton btnArchivedJournals = findViewById(R.id.btnArchivedJournals);
        btnViewJournals.setOnClickListener(v ->
                startActivity(new Intent(this, JournalsViewerActivity.class)));
        btnArchivedJournals.setOnClickListener(v -> {
            Intent intent = new Intent(this, JournalsViewerActivity.class);
            intent.putExtra(JournalsViewerActivity.EXTRA_ARCHIVED, true);
            startActivity(intent);
        });
    }

    private void renderPinState() {
        boolean hasPin = privacy.hasPin(userId);
        tvPinStatus.setText(hasPin ? R.string.settings_pin_status_set : R.string.settings_pin_status_unset);
        btnSetPin.setText(hasPin ? R.string.settings_pin_change : R.string.settings_pin_set);
        btnRemovePin.setVisibility(hasPin ? View.VISIBLE : View.GONE);
    }

    private void confirmRemovePin() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_pin_remove_confirm_title)
                .setMessage(R.string.settings_pin_remove_confirm_body)
                .setPositiveButton(R.string.settings_pin_remove, (d, w) -> {
                    privacy.clearPin(userId);
                    renderPinState();
                    Toast.makeText(this, R.string.settings_pin_removed_toast, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.back, null)
                .show();
    }

    private void showPinSetupDialog() {
        PinSetupSheet.show(getSupportFragmentManager(), this::renderPinState);
    }
}
