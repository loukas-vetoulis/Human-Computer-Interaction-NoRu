package com.human_computer_interaction.noru.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.human_computer_interaction.noru.HomeActivity;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.adapter.PracticeAdapter;
import com.human_computer_interaction.noru.model.PracticeData;

public class PracticesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_practices, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView rv = view.findViewById(R.id.rvPracticesList);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        PracticeAdapter adapter = new PracticeAdapter(PracticeData.getAll(), practice ->
                startActivity(HomeActivity.practiceDetailIntent(requireContext(), practice.id)));
        rv.setAdapter(adapter);
    }
}
