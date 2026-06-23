package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "reminder_history", indices = {
        @Index(value = {"user_id", "triggered_at"}),
        @Index(value = {"reminder_id"})
})
public class ReminderHistoryEntity {

    public static final int STATUS_SHOWN = 0;
    public static final int STATUS_SNOOZED = 1;
    public static final int STATUS_DISMISSED = 2;
    public static final int STATUS_MISSED = 3;

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "reminder_id") private long reminderId;
    @ColumnInfo(name = "user_id") private long userId;
    @ColumnInfo(name = "title") private String title;
    @ColumnInfo(name = "message") private String message;
    @ColumnInfo(name = "triggered_at") private long triggeredAt;
    @ColumnInfo(name = "status") private int status;
    @ColumnInfo(name = "note") private String note;

    public ReminderHistoryEntity(long reminderId, long userId, String title,
                                 String message, long triggeredAt, int status) {
        this.reminderId = reminderId;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.triggeredAt = triggeredAt;
        this.status = status;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getReminderId() { return reminderId; }
    public void setReminderId(long reminderId) { this.reminderId = reminderId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public long getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(long triggeredAt) { this.triggeredAt = triggeredAt; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
