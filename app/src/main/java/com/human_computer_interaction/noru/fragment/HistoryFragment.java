package com.human_computer_interaction.noru.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.adapter.JournalEntryAdapter;
import com.human_computer_interaction.noru.database.AppDatabase;
import com.human_computer_interaction.noru.database.entity.JournalEntry;
import com.human_computer_interaction.noru.database.entity.QuestionnaireSession;
import com.human_computer_interaction.noru.util.DatabaseExecutor;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HistoryFragment extends Fragment {

    private LineChart stressChart;
    private RecyclerView rvJournals;
    private TextView tvNoHistory;
    private TextView tvNoJournals;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        stressChart = view.findViewById(R.id.stressChart);
        rvJournals = view.findViewById(R.id.rvJournals);
        tvNoHistory = view.findViewById(R.id.tvNoHistory);
        tvNoJournals = view.findViewById(R.id.tvNoJournals);

        rvJournals.setLayoutManager(new LinearLayoutManager(requireContext()));

        setupChartStyle();
        loadData();
    }

    private void setupChartStyle() {
        Description desc = new Description();
        desc.setText("");
        stressChart.setDescription(desc);
        stressChart.getLegend().setEnabled(false);
        stressChart.setNoDataText(getString(R.string.no_history_yet));
        stressChart.setTouchEnabled(false);

        XAxis xAxis = stressChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));

        YAxis leftAxis = stressChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(15f);
        leftAxis.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(ContextCompat.getColor(requireContext(), R.color.divider));

        stressChart.getAxisRight().setEnabled(false);
    }

    private void loadData() {
        long userId = new PreferenceManager(requireContext()).getCurrentUserId();
        if (userId == PreferenceManager.NO_USER) return;
        DatabaseExecutor.run(() -> {
            AppDatabase db = AppDatabase.getInstance(requireContext().getApplicationContext());
            List<QuestionnaireSession> sessions = db.questionnaireDao().getRecentSessionsForUser(userId, 14);
            List<JournalEntry> entries = db.journalDao().getAllEntriesForUser(userId);
            DatabaseExecutor.runOnMainThread(() -> {
                if (!isAdded()) return;
                updateChart(sessions);
                updateJournals(entries);
            });
        });
    }

    private void updateChart(List<QuestionnaireSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            tvNoHistory.setVisibility(View.VISIBLE);
            stressChart.setVisibility(View.GONE);
            return;
        }
        tvNoHistory.setVisibility(View.GONE);
        stressChart.setVisibility(View.VISIBLE);

        Collections.reverse(sessions);
        List<Entry> points = new ArrayList<>();
        for (int i = 0; i < sessions.size(); i++) {
            points.add(new Entry(i, sessions.get(i).totalStressScore));
        }

        LineDataSet dataSet = new LineDataSet(points, "Stress");
        int primary = ContextCompat.getColor(requireContext(), R.color.noru_green_900);
        dataSet.setColor(primary);
        dataSet.setCircleColor(primary);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(ContextCompat.getColor(requireContext(), R.color.noru_mint_200));
        dataSet.setFillAlpha(180);

        stressChart.setData(new LineData(dataSet));
        stressChart.invalidate();
    }

    private void updateJournals(List<JournalEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            tvNoJournals.setVisibility(View.VISIBLE);
            rvJournals.setVisibility(View.GONE);
            return;
        }
        tvNoJournals.setVisibility(View.GONE);
        rvJournals.setVisibility(View.VISIBLE);
        rvJournals.setAdapter(new JournalEntryAdapter(entries));
    }
}
