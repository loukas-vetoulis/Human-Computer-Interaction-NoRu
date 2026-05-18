package com.human_computer_interaction.noru.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.auth.AuthActivity;
import com.human_computer_interaction.noru.auth.AuthRepository;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.User;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvProfileName = view.findViewById(R.id.tvProfileName);
        TextView tvTotalSessions = view.findViewById(R.id.tvTotalSessions);
        TextView tvCheckIns = view.findViewById(R.id.tvCheckIns);
        TextView tvJournalCount = view.findViewById(R.id.tvJournalCount);
        MaterialButton btnSettings = view.findViewById(R.id.btnSettings);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        PreferenceManager prefs = new PreferenceManager(requireContext());
        long userId = prefs.getCurrentUserId();
        tvTotalSessions.setText(String.valueOf(prefs.getTotalSessions(userId)));

        if (userId != PreferenceManager.NO_USER) {
            AuthRepository repo = new AuthRepository(requireContext());
            DatabaseExecutor.run(() -> {
                User user = repo.findById(userId);
                AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
                int checkIns = db.questionnaireDao().getTotalCountForUser(userId);
                int journals = db.journalDao().getTotalCountForUser(userId);
                DatabaseExecutor.runOnMainThread(() -> {
                    if (!isAdded()) return;
                    if (user != null && user.name != null && !user.name.isEmpty()) {
                        tvProfileName.setText(user.name);
                    }
                    tvCheckIns.setText(String.valueOf(checkIns));
                    tvJournalCount.setText(String.valueOf(journals));
                });
            });
        }

        btnSettings.setOnClickListener(v ->
                Toast.makeText(requireContext(), R.string.settings_coming_soon, Toast.LENGTH_SHORT).show());

        btnLogout.setOnClickListener(v -> {
            prefs.clearSession();
            Intent intent = new Intent(requireContext(), AuthActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }
}
