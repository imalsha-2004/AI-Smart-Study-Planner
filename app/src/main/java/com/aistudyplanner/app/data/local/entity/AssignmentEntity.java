package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "assignments")
public class AssignmentEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id") private long userId;
    @ColumnInfo(name = "title") private String title;
    @ColumnInfo(name = "description") private String description;
    @ColumnInfo(name = "subject") private String subject;
    @ColumnInfo(name = "due_date") private long dueDate;
    @ColumnInfo(name = "priority") private int priority;
    @ColumnInfo(name = "status") private int status;
    @ColumnInfo(name = "progress") private int progress;
    @ColumnInfo(name = "attachment_uri") private String attachmentUri;
    @ColumnInfo(name = "attachment_name") private String attachmentName;
    @ColumnInfo(name = "submission_date") private long submissionDate;
    @ColumnInfo(name = "reminder_time") private long reminderTime;
    @ColumnInfo(name = "reminder_enabled") private boolean reminderEnabled;
    @ColumnInfo(name = "created_at") private long createdAt;
    @ColumnInfo(name = "updated_at") private long updatedAt;

    public AssignmentEntity(long userId, String title, String description,
                            String subject, long dueDate, int priority) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = 0;
        this.progress = 0;
        this.reminderEnabled = false;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }
    public String getAttachmentUri() { return attachmentUri; }
    public void setAttachmentUri(String attachmentUri) { this.attachmentUri = attachmentUri; }
    public String getAttachmentName() { return attachmentName; }
    public void setAttachmentName(String attachmentName) { this.attachmentName = attachmentName; }
    public long getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(long submissionDate) { this.submissionDate = submissionDate; }
    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }
    public boolean isReminderEnabled() { return reminderEnabled; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
