package com.human_computer_interaction.noru.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.human_computer_interaction.noru.HomeActivity;
import com.human_computer_interaction.noru.R;
import com.human_computer_interaction.noru.adapter.PracticeAdapter;
import com.human_computer_interaction.noru.model.PracticeData;
import com.human_computer_interaction.noru.util.PreferenceManager;

import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupGreeting(view);
        setupFeatured(view);
        setupPracticeGrid(view);
    }

    private void setupGreeting(View view) {
        TextView tvTime = view.findViewById(R.id.tvGreetingTime);
        TextView tvUser = view.findViewById(R.id.tvGreetingUser);

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingRes;
        if (hour < 12) {
            greetingRes = R.string.good_morning;
        } else if (hour < 18) {
            greetingRes = R.string.good_afternoon;
        } else {
            greetingRes = R.string.good_evening;
        }
        tvTime.setText(greetingRes);

        String name = new PreferenceManager(requireContext()).getUserName();
        if (name == null || name.isEmpty()) {
            tvUser.setText(R.string.greeting_default);
        } else {
            tvUser.setText(getString(R.string.greeting_default) + ", " + name);
        }
    }

    private void setupFeatured(View view) {
        CardView card = view.findViewById(R.id.cardFeatured);
        MaterialButton btnStart = view.findViewById(R.id.btnStartFeatured);
        TextView tvName = view.findViewById(R.id.tvFeaturedName);
        TextView tvSubtitle = view.findViewById(R.id.tvFeaturedSubtitle);

        PracticeData featured = PracticeData.getById(PracticeData.ID_BREATHE);
        tvName.setText(featured.nameRes);
        tvSubtitle.setText(getString(R.string.min_format, featured.durationMinutes)
                + "  ·  " + getString(featured.levelRes));

        View.OnClickListener openDetail = v ->
                startActivity(HomeActivity.practiceDetailIntent(requireContext(), featured.id));
        card.setOnClickListener(openDetail);
        btnStart.setOnClickListener(openDetail);
    }

    private void setupPracticeGrid(View view) {
        RecyclerView rv = view.findViewById(R.id.rvPractices);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        List<PracticeData> practices = PracticeData.getAll();
        PracticeAdapter adapter = new PracticeAdapter(practices, practice ->
                startActivity(HomeActivity.practiceDetailIntent(requireContext(), practice.id)));
        rv.setAdapter(adapter);
    }
}
