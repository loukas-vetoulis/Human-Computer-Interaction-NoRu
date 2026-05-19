package com.human_computer_interaction.noru.privacy;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class PinSetupSheet extends BottomSheetDialogFragment {

    public interface OnPinSaved {
        void onPinSaved();
    }

    private OnPinSaved listener;

    public void setOnPinSaved(OnPinSaved l) {
        this.listener = l;
    }

    public static PinSetupSheet show(FragmentManager fm, OnPinSaved l) {
        PinSetupSheet sheet = new PinSetupSheet();
        sheet.listener = l;
        sheet.show(fm, "PinSetupSheet");
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_pin_setup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextInputEditText et1 = view.findViewById(R.id.etPin1);
        TextInputEditText et2 = view.findViewById(R.id.etPin2);
        TextView tvError = view.findViewById(R.id.tvPinError);
        MaterialButton btnSave = view.findViewById(R.id.btnSheetSave);
        MaterialButton btnCancel = view.findViewById(R.id.btnSheetCancel);

        btnCancel.setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> {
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
            PreferenceManager prefs = new PreferenceManager(requireContext());
            JournalPrivacy privacy = new JournalPrivacy(prefs);
            privacy.setPin(prefs.getCurrentUserId(), p1);
            Toast.makeText(requireContext(), R.string.settings_pin_saved_toast, Toast.LENGTH_SHORT).show();
            if (listener != null) listener.onPinSaved();
            dismiss();
        });
    }
}
