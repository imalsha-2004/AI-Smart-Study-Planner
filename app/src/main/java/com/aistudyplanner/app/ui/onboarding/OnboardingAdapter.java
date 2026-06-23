package com.aistudyplanner.app.ui.onboarding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aistudyplanner.app.R;
import com.airbnb.lottie.LottieAnimationView;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolder> {

    private final OnboardingItem[] items;
    private int currentPage = 0;

    public OnboardingAdapter(OnboardingItem[] items) { this.items = items; }

    public void onPageSelected(int position) {
        currentPage = position;
        notifyItemChanged(position, "REPLAY");
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int i) {
        OnboardingItem item = items[i];
        h.title.setText(item.getTitle());
        h.desc.setText(item.getDescription());

        if (item.hasAnimation()) {
            h.lottie.setVisibility(View.VISIBLE);
            h.image.setVisibility(View.GONE);
            h.lottie.setAnimation(item.getAnimationRes());
            h.lottie.setMinFrame(0);
            h.lottie.setMaxFrame(item.getMaxFrame() > 0 ? item.getMaxFrame() : Integer.MAX_VALUE);
            h.lottie.playAnimation();
        } else {
            h.lottie.setVisibility(View.GONE);
            h.image.setVisibility(View.VISIBLE);
            h.image.setImageResource(item.getImageRes());
        }

        h.title.setTranslationY(0f);
        h.title.setAlpha(1f);
        h.desc.setTranslationY(0f);
        h.desc.setAlpha(1f);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int i, @NonNull List<Object> payloads) {
        if (payloads.isEmpty()) {
            onBindViewHolder(h, i);
        } else {
            for (Object p : payloads) {
                if ("REPLAY".equals(p)) {
                    if (items[i].hasAnimation()) {
                        h.lottie.setVisibility(View.VISIBLE);
                        h.image.setVisibility(View.GONE);
                        h.lottie.setProgress(0f);
                        h.lottie.resumeAnimation();
                    }

                    h.title.setTranslationY(30f);
                    h.title.setAlpha(0f);
                    h.title.animate().translationY(0f).alpha(1f)
                            .setDuration(400).setStartDelay(100).start();

                    h.desc.setTranslationY(20f);
                    h.desc.setAlpha(0f);
                    h.desc.animate().translationY(0f).alpha(1f)
                            .setDuration(400).setStartDelay(200).start();
                }
            }
        }
    }

    @Override
    public int getItemCount() { return items.length; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LottieAnimationView lottie;
        ImageView image;
        TextView title, desc;

        ViewHolder(View v) {
            super(v);
            lottie = v.findViewById(R.id.onboard_lottie);
            image = v.findViewById(R.id.onboard_image);
            title = v.findViewById(R.id.onboard_title);
            desc = v.findViewById(R.id.onboard_desc);
        }
    }
}
