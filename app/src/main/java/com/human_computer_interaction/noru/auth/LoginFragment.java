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

public class LoginFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        TextInputEditText etPassword = view.findViewById(R.id.etPassword);
        TextView tvError = view.findViewById(R.id.tvError);
        MaterialButton btnLogin = view.findViewById(R.id.btnLogin);
        TextView tvSwitchSignup = view.findViewById(R.id.tvSwitchSignup);

        AuthRepository repo = new AuthRepository(requireContext());

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString();
            String pw = etPassword.getText() == null ? "" : etPassword.getText().toString();
            tvError.setVisibility(View.GONE);
            btnLogin.setEnabled(false);
            DatabaseExecutor.run(() -> {
                AuthResult result = repo.logIn(email, pw);
                DatabaseExecutor.runOnMainThread(() -> {
                    if (!isAdded()) return;
                    btnLogin.setEnabled(true);
                    if (result.isSuccess()) {
                        ((AuthActivity) requireActivity()).onAuthenticated(result.user);
                    } else {
                        tvError.setText(messageFor(result.errorMessage));
                        tvError.setVisibility(View.VISIBLE);
                    }
                });
            });
        });

        tvSwitchSignup.setOnClickListener(v ->
                ((AuthActivity) requireActivity()).showFragment(new SignUpFragment(), false));
    }

    private int messageFor(String code) {
        switch (code) {
            case "invalid_input": return R.string.auth_error_invalid_input;
            case "no_account": return R.string.auth_error_no_account;
            case "wrong_password": return R.string.auth_error_wrong_password;
            default: return R.string.auth_error_generic;
        }
    }
}
