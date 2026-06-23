package com.aistudyplanner.app.model;

public class StudyStats {

    private float totalHours;
    private int totalSessions;
    private int streakDays;
    private int avgMinutes;

    public StudyStats(float totalHours, int totalSessions, int streakDays, int avgMinutes) {
        this.totalHours = totalHours;
        this.totalSessions = totalSessions;
        this.streakDays = streakDays;
        this.avgMinutes = avgMinutes;
    }

    public float getTotalHours() { return totalHours; }
    public int getTotalSessions() { return totalSessions; }
    public int getStreakDays() { return streakDays; }
    public int getAvgMinutes() { return avgMinutes; }
}
