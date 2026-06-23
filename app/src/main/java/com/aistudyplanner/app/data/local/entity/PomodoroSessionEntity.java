package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pomodoro_sessions")
public class PomodoroSessionEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id") private long userId;
    @ColumnInfo(name = "type") private String type;
    @ColumnInfo(name = "duration_min") private int durationMinutes;
    @ColumnInfo(name = "actual_min") private int actualMinutes;
    @ColumnInfo(name = "start_time") private long startTime;
    @ColumnInfo(name = "end_time") private long endTime;
    @ColumnInfo(name = "completed") private boolean completed;
    @ColumnInfo(name = "created_at") private long createdAt;

    public PomodoroSessionEntity(long userId, String type, int durationMinutes,
                                  int actualMinutes, long startTime, long endTime) {
        this.userId = userId;
        this.type = type;
        this.durationMinutes = durationMinutes;
        this.actualMinutes = actualMinutes;
        this.startTime = startTime;
        this.endTime = endTime;
        this.completed = true;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public int getActualMinutes() { return actualMinutes; }
    public void setActualMinutes(int actualMinutes) { this.actualMinutes = actualMinutes; }
    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }
    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
