package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "exams")
public class ExamEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id") private long userId;
    @ColumnInfo(name = "title") private String title;
    @ColumnInfo(name = "subject") private String subject;
    @ColumnInfo(name = "exam_date") private long examDate;
    @ColumnInfo(name = "duration_minutes") private int durationMinutes;
    @ColumnInfo(name = "location") private String location;
    @ColumnInfo(name = "notes") private String notes;
    @ColumnInfo(name = "color_code") private String colorCode;
    @ColumnInfo(name = "priority") private int priority;
    @ColumnInfo(name = "reminder_before_minutes") private int reminderBeforeMinutes;
    @ColumnInfo(name = "reminder_scheduled") private boolean reminderScheduled;
    @ColumnInfo(name = "is_completed") private boolean isCompleted;
    @ColumnInfo(name = "created_at") private long createdAt;

    public ExamEntity(long userId, String title, String subject,
                      long examDate, int durationMinutes) {
        this.userId = userId;
        this.title = title;
        this.subject = subject;
        this.examDate = examDate;
        this.durationMinutes = durationMinutes;
        this.priority = 2;
        this.reminderBeforeMinutes = 1440;
        this.reminderScheduled = false;
        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public long getExamDate() { return examDate; }
    public void setExamDate(long examDate) { this.examDate = examDate; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getColorCode() { return colorCode; }
    public void setColorCode(String colorCode) { this.colorCode = colorCode; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public int getReminderBeforeMinutes() { return reminderBeforeMinutes; }
    public void setReminderBeforeMinutes(int reminderBeforeMinutes) { this.reminderBeforeMinutes = reminderBeforeMinutes; }
    public boolean isReminderScheduled() { return reminderScheduled; }
    public void setReminderScheduled(boolean reminderScheduled) { this.reminderScheduled = reminderScheduled; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
