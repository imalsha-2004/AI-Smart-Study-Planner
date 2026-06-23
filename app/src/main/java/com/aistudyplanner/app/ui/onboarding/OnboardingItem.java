package com.aistudyplanner.app.ui.onboarding;

public class OnboardingItem {

    private int imageRes;
    private int animationRes;
    private int maxFrame;
    private String title;
    private String description;

    public OnboardingItem(int imageRes, String title, String description) {
        this.imageRes = imageRes;
        this.animationRes = -1;
        this.maxFrame = -1;
        this.title = title;
        this.description = description;
    }

    public OnboardingItem(int imageRes, int animationRes, String title, String description) {
        this(imageRes, animationRes, -1, title, description);
    }

    public OnboardingItem(int imageRes, int animationRes, int maxFrame, String title, String description) {
        this.imageRes = imageRes;
        this.animationRes = animationRes;
        this.maxFrame = maxFrame;
        this.title = title;
        this.description = description;
    }

    public int getImageRes() { return imageRes; }
    public int getAnimationRes() { return animationRes; }
    public int getMaxFrame() { return maxFrame; }
    public boolean hasAnimation() { return animationRes != -1; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
