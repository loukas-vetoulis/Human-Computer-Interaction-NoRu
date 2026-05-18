package com.human_computer_interaction.noru.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.util.DatabaseExecutor;

public class SignUpFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_signup, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        TextInputEditText etPassword = view.findViewById(R.id.etPassword);
        TextView tvError = view.findViewById(R.id.tvError);
        MaterialButton btnSignUp = view.findViewById(R.id.btnSignUp);
        TextView tvSwitchLogin = view.findViewById(R.id.tvSwitchLogin);

        AuthRepository repo = new AuthRepository(requireContext());

        btnSignUp.setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString();
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString();
            String pw = etPassword.getText() == null ? "" : etPassword.getText().toString();
            tvError.setVisibility(View.GONE);
            btnSignUp.setEnabled(false);
            DatabaseExecutor.run(() -> {
                AuthResult result = repo.signUp(email, name, pw);
                DatabaseExecutor.runOnMainThread(() -> {
                    if (!isAdded()) return;
                    btnSignUp.setEnabled(true);
                    if (result.isSuccess()) {
                        ((AuthActivity) requireActivity()).onAuthenticated(result.user);
                    } else {
                        tvError.setText(messageFor(result.errorMessage));
                        tvError.setVisibility(View.VISIBLE);
                    }
                });
            });
        });

        tvSwitchLogin.setOnClickListener(v ->
                ((AuthActivity) requireActivity()).showFragment(new LoginFragment(), false));
    }

    private int messageFor(String code) {
        switch (code) {
            case "invalid_input": return R.string.auth_error_invalid_signup;
            case "email_taken": return R.string.auth_error_email_taken;
            default: return R.string.auth_error_generic;
        }
    }
}
