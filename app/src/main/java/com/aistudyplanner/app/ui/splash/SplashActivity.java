package com.aistudyplanner.app.ui.splash;

import android.animation.Animator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.auth.LoginActivity;
import com.aistudyplanner.app.ui.main.MainActivity;
import com.aistudyplanner.app.ui.onboarding.OnboardingActivity;
import com.aistudyplanner.app.util.SessionManager;
import com.airbnb.lottie.LottieAnimationView;

// Launcher activity — plays Lottie animation, then fades in app name + tagline
// Navigates to Onboarding / Login / Main based on session state
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_MIN_DURATION = 3000;
    private static final int FADE_DURATION = 600;
    private long startTime;
    private LottieAnimationView lottie;
    private View appName, tagline, circleTop, circleBottom, circleMid;
    private boolean animationEnded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        startTime = System.currentTimeMillis();

        lottie = findViewById(R.id.lottie_splash);
        appName = findViewById(R.id.app_name);
        tagline = findViewById(R.id.tagline);
        circleTop = findViewById(R.id.circle_top);
        circleBottom = findViewById(R.id.circle_bottom);
        circleMid = findViewById(R.id.circle_mid);

        lottie.addAnimatorListener(new Animator.AnimatorListener() {
            @Override public void onAnimationStart(Animator animation) {}
            @Override public void onAnimationEnd(Animator animation) { onLottieDone(); }
            @Override public void onAnimationCancel(Animator animation) { onLottieDone(); }
            @Override public void onAnimationRepeat(Animator animation) {}
        });

        circleTop.animate().translationYBy(-40f).setDuration(1800).setInterpolator(new AccelerateDecelerateInterpolator()).start();
        circleBottom.animate().translationYBy(30f).setDuration(1800).setInterpolator(new AccelerateDecelerateInterpolator()).start();
        circleMid.animate().translationXBy(-50f).translationYBy(-30f).setDuration(2000).setInterpolator(new AccelerateDecelerateInterpolator()).start();
    }

    private void onLottieDone() {
        lottie.animate().scaleX(0.85f).scaleY(0.85f).setDuration(400)
                .setInterpolator(new AccelerateDecelerateInterpolator()).start();
        lottie.animate().alpha(0.7f).setDuration(400).start();

        appName.postDelayed(() -> animateTextIn(), 100);
    }

    private void animateTextIn() {
        appName.setAlpha(0f);
        appName.setTranslationY(30f);
        appName.animate().alpha(1f).translationY(0f).setDuration(FADE_DURATION)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    tagline.setAlpha(0f);
                    tagline.setTranslationY(20f);
                    tagline.animate().alpha(1f).translationY(0f).setDuration(FADE_DURATION)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .withEndAction(this::navigateAfterDelay);
                }).start();
    }

    private void navigateAfterDelay() {
        animationEnded = true;
        long elapsed = System.currentTimeMillis() - startTime;
        long remaining = SPLASH_MIN_DURATION - elapsed;
        if (remaining > 0) {
            lottie.postDelayed(this::navigateToNext, remaining);
        } else {
            navigateToNext();
        }
    }

    private void navigateToNext() {
        SessionManager sessionManager = new SessionManager(this);

        Intent intent;
        if (sessionManager.isSessionValid()) {
            intent = new Intent(this, MainActivity.class);
        } else if (sessionManager.isLoggedIn()) {
            sessionManager.logout();
            intent = new Intent(this, LoginActivity.class);
        } else if (sessionManager.isOnboardingDone()) {
            intent = new Intent(this, LoginActivity.class);
        } else {
            intent = new Intent(this, OnboardingActivity.class);
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
