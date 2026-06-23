package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects", indices = {
        @Index(value = {"user_id", "name"}, unique = true)
})
public class SubjectEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id")
    private long userId;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "color")
    private int color;

    @ColumnInfo(name = "priority")
    private int priority;

    @ColumnInfo(name = "target_hours_per_week")
    private float targetHoursPerWeek;

    @ColumnInfo(name = "exam_date")
    private Long examDate;

    @ColumnInfo(name = "difficulty")
    private int difficulty;

    @ColumnInfo(name = "notes")
    private String notes;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public SubjectEntity() {}

    public SubjectEntity(long userId, String name, int color, int priority) {
        this.userId = userId;
        this.name = name;
        this.color = color;
        this.priority = priority;
        this.difficulty = 3;
        this.targetHoursPerWeek = 3.0f;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public float getTargetHoursPerWeek() { return targetHoursPerWeek; }
    public void setTargetHoursPerWeek(float targetHoursPerWeek) { this.targetHoursPerWeek = targetHoursPerWeek; }
    public Long getExamDate() { return examDate; }
    public void setExamDate(Long examDate) { this.examDate = examDate; }
    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
