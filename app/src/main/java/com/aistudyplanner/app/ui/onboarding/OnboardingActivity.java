package com.aistudyplanner.app.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.auth.LoginActivity;
import com.aistudyplanner.app.util.SessionManager;
import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

// 4-page ViewPager2 onboarding with Lottie animations, parallax transitions,
// and skip/next/get-started navigation flow
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private TabLayout tabs;
    private MaterialButton nextBtn;
    private TextView skipBtn;
    private OnboardingAdapter adapter;
    private OnboardingItem[] items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.view_pager);
        tabs = findViewById(R.id.tabs);
        nextBtn = findViewById(R.id.btn_next);
        skipBtn = findViewById(R.id.btn_skip);

        items = new OnboardingItem[]{
                new OnboardingItem(R.drawable.ic_onboarding_1, R.raw.onboarding_study,
                        getString(R.string.onboarding_title_1),
                        getString(R.string.onboarding_desc_1)),
                new OnboardingItem(R.drawable.ic_onboarding_2, R.raw.onboarding_target,
                        getString(R.string.onboarding_title_2),
                        getString(R.string.onboarding_desc_2)),
                new OnboardingItem(R.drawable.ic_onboarding_3, R.raw.onboarding_growth,
                        getString(R.string.onboarding_title_3),
                        getString(R.string.onboarding_desc_3)),
                new OnboardingItem(R.drawable.ic_onboarding_4, R.raw.onboarding_complete,
                        getString(R.string.onboarding_title_4),
                        getString(R.string.onboarding_desc_4))
        };

        adapter = new OnboardingAdapter(items);
        viewPager.setAdapter(adapter);
        viewPager.setPageTransformer(new ParallaxDepthTransformer());

        new TabLayoutMediator(tabs, viewPager, (tab, pos) -> {}).attach();

        skipBtn.setOnClickListener(v -> goToAuth());
        nextBtn.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() < items.length - 1) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1, true);
            } else {
                goToAuth();
            }
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int pos) {
                updateButtonState(pos);
                adapter.onPageSelected(pos);
            }
        });

        updateButtonState(0);
        viewPager.post(() -> adapter.onPageSelected(0));
    }

    private void updateButtonState(int pos) {
        if (pos == items.length - 1) {
            nextBtn.setText(R.string.get_started);
            nextBtn.setIconResource(R.drawable.ic_check);
            skipBtn.setVisibility(View.GONE);
            skipBtn.animate().alpha(0f).setDuration(200).start();
        } else {
            nextBtn.setText(R.string.next);
            nextBtn.setIconResource(R.drawable.ic_arrow_forward);
            skipBtn.setVisibility(View.VISIBLE);
            skipBtn.setAlpha(1f);
        }
    }

    private void goToAuth() {
        new SessionManager(this).setOnboardingDone();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    public static class ParallaxDepthTransformer implements ViewPager2.PageTransformer {
        @Override
        public void transformPage(View page, float position) {
            if (position < -1 || position > 1) {
                page.setAlpha(1f);
                page.setScaleX(1f);
                page.setScaleY(1f);
                page.setTranslationX(0f);
                return;
            }

            if (position <= 0) {
                page.setAlpha(1f + position * 0.3f);
                page.setScaleX(1f + 0.12f * position);
                page.setScaleY(1f + 0.12f * position);
                page.setTranslationX(0f);

                if (page instanceof ViewGroup) {
                    ViewGroup container = (ViewGroup) page;
                    for (int i = 0; i < container.getChildCount(); i++) {
                        View child = container.getChildAt(i);
                        if (child instanceof LottieAnimationView) {
                            child.setTranslationX(page.getWidth() * position * 0.15f);
                        }
                    }
                }
            } else {
                page.setAlpha(1f - position * 0.4f);
                page.setScaleX(1f - position * 0.12f);
                page.setScaleY(1f - position * 0.12f);
                page.setTranslationX(-page.getWidth() * position * 0.3f);
            }
        }
    }
}
