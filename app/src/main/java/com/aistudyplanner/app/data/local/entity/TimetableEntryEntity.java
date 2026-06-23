package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "timetable_entries", indices = {
        @Index(value = {"user_id", "date"}),
        @Index(value = {"user_id", "subject"})
})
public class TimetableEntryEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "subject")
    private String subject;

    @ColumnInfo(name = "date")
    private long date;

    @ColumnInfo(name = "start_time")
    private long startTime;

    @ColumnInfo(name = "end_time")
    private long endTime;

    @ColumnInfo(name = "duration_minutes")
    private int durationMinutes;

    @ColumnInfo(name = "priority")
    private int priority;

    @ColumnInfo(name = "is_ai_generated")
    private boolean isAiGenerated;

    @ColumnInfo(name = "is_completed")
    private boolean isCompleted;

    @ColumnInfo(name = "note")
    private String note;

    @ColumnInfo(name = "color")
    private int color;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public TimetableEntryEntity() {}

    public TimetableEntryEntity(long userId, String subject, long date, long startTime,
                                long endTime, int durationMinutes, int priority,
                                boolean isAiGenerated, int color) {
        this.userId = userId;
        this.subject = subject;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
        this.priority = priority;
        this.isAiGenerated = isAiGenerated;
        this.isCompleted = false;
        this.color = color;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }
    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public boolean isAiGenerated() { return isAiGenerated; }
    public void setAiGenerated(boolean aiGenerated) { isAiGenerated = aiGenerated; }
    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
