package com.hirusha.solemate.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hirusha.solemate.R;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolder> {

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
    private static final int[] IMAGES = {
            R.drawable.ic_onboarding_1,
            R.drawable.ic_onboarding_2,
            R.drawable.ic_onboarding_3
    };

    private final Context context;

    public OnboardingAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_onboarding_slide, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        h.ivSlide.setImageResource(IMAGES[position]);
        h.tvTitle.setText(context.getString(TITLES[position]));
        h.tvDesc.setText(context.getString(DESCRIPTIONS[position]));
    }

    @Override
    public int getItemCount() {
        return TITLES.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivSlide;
        TextView tvTitle, tvDesc;

        ViewHolder(View v) {
            super(v);
            ivSlide = v.findViewById(R.id.ivSlide);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvDesc = v.findViewById(R.id.tvDesc);
        }
    }
}
