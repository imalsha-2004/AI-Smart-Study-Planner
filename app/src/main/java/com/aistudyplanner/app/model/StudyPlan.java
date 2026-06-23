package com.aistudyplanner.app.model;

public class StudyPlan {

    private String subject;
    private int durationMinutes;
    private int startHour;
    private int endHour;

    public StudyPlan(String subject, int durationMinutes, int startHour, int endHour) {
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public String getSubject() { return subject; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
    public String getTimeSlot() {
        return String.format("%02d:00 - %02d:%02d", startHour, endHour / 1, endHour % 1 * 60);
    }
}
