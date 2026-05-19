package com.human_computer_interaction.noru;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.privacy.JournalPrivacy;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class SettingsActivity extends AppCompatActivity {

    private long userId;
    private JournalPrivacy privacy;
    private MaterialSwitch switchLockJournal;
    private MaterialButton btnChangePin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        PreferenceManager prefs = new PreferenceManager(this);
        userId = prefs.getCurrentUserId();
        privacy = new JournalPrivacy(prefs);

        ImageButton btnBack = findViewById(R.id.btnBack);
        MaterialSwitch switchSaveJournal = findViewById(R.id.switchSaveJournal);
        switchLockJournal = findViewById(R.id.switchLockJournal);
        btnChangePin = findViewById(R.id.btnChangePin);

        btnBack.setOnClickListener(v -> finish());

        switchSaveJournal.setChecked(privacy.isSavingEnabled(userId));
        switchSaveJournal.setOnCheckedChangeListener((b, checked) -> privacy.setSavingEnabled(userId, checked));

        boolean hasPin = privacy.hasPin(userId);
        switchLockJournal.setChecked(hasPin);
        btnChangePin.setVisibility(hasPin ? View.VISIBLE : View.GONE);
        switchLockJournal.setOnCheckedChangeListener((b, checked) -> {
            if (checked) {
                if (!privacy.hasPin(userId)) showPinSetupDialog();
            } else {
                privacy.clearPin(userId);
                btnChangePin.setVisibility(View.GONE);
            }
        });
        btnChangePin.setOnClickListener(v -> showPinSetupDialog());
    }

    private void showPinSetupDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_pin_setup, null);
        TextInputEditText et1 = view.findViewById(R.id.etPin1);
        TextInputEditText et2 = view.findViewById(R.id.etPin2);
        TextView tvError = view.findViewById(R.id.tvPinError);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton(R.string.pin_setup_save, null)
                .setNegativeButton(R.string.skip, (d, w) -> {
                    if (!privacy.hasPin(userId)) {
                        switchLockJournal.setOnCheckedChangeListener(null);
                        switchLockJournal.setChecked(false);
                        rewireLockSwitch();
                    }
                })
                .setOnCancelListener(d -> {
                    if (!privacy.hasPin(userId)) {
                        switchLockJournal.setOnCheckedChangeListener(null);
                        switchLockJournal.setChecked(false);
                        rewireLockSwitch();
                    }
                })
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String p1 = et1.getText() == null ? "" : et1.getText().toString();
            String p2 = et2.getText() == null ? "" : et2.getText().toString();
            if (p1.length() != 4 || !TextUtils.isDigitsOnly(p1)) {
                tvError.setText(R.string.pin_error_format);
                tvError.setVisibility(View.VISIBLE);
                return;
            }
            if (!p1.equals(p2)) {
                tvError.setText(R.string.pin_error_mismatch);
                tvError.setVisibility(View.VISIBLE);
                return;
            }
            privacy.setPin(userId, p1);
            btnChangePin.setVisibility(View.VISIBLE);
            dialog.dismiss();
        });
    }

    private void rewireLockSwitch() {
        switchLockJournal.setOnCheckedChangeListener((b, checked) -> {
            if (checked) {
                if (!privacy.hasPin(userId)) showPinSetupDialog();
            } else {
                privacy.clearPin(userId);
                btnChangePin.setVisibility(View.GONE);
            }
        });
    }
}
