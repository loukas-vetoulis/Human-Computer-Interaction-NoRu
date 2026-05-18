package com.human_computer_interaction.noru.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.human_computer_interaction.noru.R;

public class OnboardingPagerAdapter extends RecyclerView.Adapter<OnboardingPagerAdapter.SlideViewHolder> {

    public static final int PAGE_COUNT = 3;

    private static final int[] TITLES = {
            R.string.onboarding_title_1,
            R.string.onboarding_title_2,
            R.string.onboarding_title_3
    };

    private static final int[] DESCRIPTIONS = {
            R.string.onboarding_desc_1,
            R.string.onboarding_desc_2,
            R.string.onboarding_desc_3
    };

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding_slide, parent, false);
        return new SlideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        holder.title.setText(TITLES[position]);
        holder.description.setText(DESCRIPTIONS[position]);
        holder.hero.setVisibility(position == 0 ? View.VISIBLE : View.INVISIBLE);
        holder.logo.setVisibility(position == 0 ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    public int getItemCount() {
        return PAGE_COUNT;
    }

    static class SlideViewHolder extends RecyclerView.ViewHolder {
        final View hero;
        final ImageView logo;
        final TextView title;
        final TextView description;

        SlideViewHolder(@NonNull View itemView) {
            super(itemView);
            hero = itemView.findViewById(R.id.heroBox);
            logo = itemView.findViewById(R.id.ivSlideLogo);
            title = itemView.findViewById(R.id.tvSlideTitle);
            description = itemView.findViewById(R.id.tvSlideDescription);
        }
    }
}
