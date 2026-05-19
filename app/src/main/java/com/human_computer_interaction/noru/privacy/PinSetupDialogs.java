package com.human_computer_interaction.noru.privacy;

import android.app.Activity;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.R;

public final class PinSetupDialogs {

    public interface OnSaved {
        void onSaved();
    }

    private PinSetupDialogs() {
    }

    public static void show(Activity activity, JournalPrivacy privacy, long userId, OnSaved onSaved) {
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_pin_setup, null);
        TextInputEditText et1 = view.findViewById(R.id.etPin1);
        TextInputEditText et2 = view.findViewById(R.id.etPin2);
        TextView tvError = view.findViewById(R.id.tvPinError);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .setPositiveButton(R.string.pin_setup_save, null)
                .setNegativeButton(R.string.back, null)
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
            Toast.makeText(activity, R.string.settings_pin_saved_toast, Toast.LENGTH_SHORT).show();
            if (onSaved != null) onSaved.onSaved();
            dialog.dismiss();
        });
    }
}
