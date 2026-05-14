package com.human_computer_interaction.noru.fragment;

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
import com.human_computer_interaction.noru.database.AppDatabase;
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

        TextView tvTotalSessions = view.findViewById(R.id.tvTotalSessions);
        TextView tvCheckIns = view.findViewById(R.id.tvCheckIns);
        TextView tvJournalCount = view.findViewById(R.id.tvJournalCount);
        MaterialButton btnSettings = view.findViewById(R.id.btnSettings);

        PreferenceManager prefs = new PreferenceManager(requireContext());
        tvTotalSessions.setText(String.valueOf(prefs.getTotalSessions()));

        DatabaseExecutor.run(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
            int checkIns = db.questionnaireDao().getTotalCount();
            int journals = db.journalDao().getTotalCount();
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                tvCheckIns.setText(String.valueOf(checkIns));
                tvJournalCount.setText(String.valueOf(journals));
            });
        });

        btnSettings.setOnClickListener(v ->
                Toast.makeText(requireContext(), R.string.settings_coming_soon, Toast.LENGTH_SHORT).show());
    }
}
