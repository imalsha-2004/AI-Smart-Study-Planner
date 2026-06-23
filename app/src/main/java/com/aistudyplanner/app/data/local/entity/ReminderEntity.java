package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reminders")
public class ReminderEntity {

    public static final int REPEAT_NONE = 0;
    public static final int REPEAT_DAILY = 1;
    public static final int REPEAT_WEEKLY = 2;
    public static final int REPEAT_MONTHLY = 3;
    public static final int REPEAT_CUSTOM = 4;

    public static final int CATEGORY_STUDY = 0;
    public static final int CATEGORY_BREAK = 1;
    public static final int CATEGORY_REVIEW = 2;
    public static final int CATEGORY_EXAM = 3;
    public static final int CATEGORY_CUSTOM = 4;

    public static final int FIRE_MODE_EXACT = 0;
    public static final int FIRE_MODE_SNOOZE = 1;

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id") private long userId;
    @ColumnInfo(name = "title") private String title;
    @ColumnInfo(name = "message") private String message;
    @ColumnInfo(name = "remind_at") private long reminderTime;
    @ColumnInfo(name = "repeat_interval") private int repeatInterval;
    @ColumnInfo(name = "repeat_type") private int repeatType;
    @ColumnInfo(name = "repeat_days_of_week") private int repeatDaysOfWeek;
    @ColumnInfo(name = "category") private int category;
    @ColumnInfo(name = "active") private boolean active;
    @ColumnInfo(name = "is_system_reminder") private boolean isSystemReminder;
    @ColumnInfo(name = "last_triggered_at") private long lastTriggeredAt;
    @ColumnInfo(name = "snoozed_until") private long snoozedUntil;
    @ColumnInfo(name = "fire_count") private int fireCount;
    @ColumnInfo(name = "created_at") private long createdAt;

    public ReminderEntity(long userId, String title, String message, long reminderTime) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.reminderTime = reminderTime;
        this.repeatType = REPEAT_NONE;
        this.repeatInterval = 0;
        this.repeatDaysOfWeek = 0;
        this.category = CATEGORY_STUDY;
        this.active = true;
        this.isSystemReminder = false;
        this.lastTriggeredAt = 0;
        this.snoozedUntil = 0;
        this.fireCount = 0;
        this.createdAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }
    public int getRepeatInterval() { return repeatInterval; }
    public void setRepeatInterval(int repeatInterval) { this.repeatInterval = repeatInterval; }
    public int getRepeatType() { return repeatType; }
    public void setRepeatType(int repeatType) { this.repeatType = repeatType; }
    public int getRepeatDaysOfWeek() { return repeatDaysOfWeek; }
    public void setRepeatDaysOfWeek(int repeatDaysOfWeek) { this.repeatDaysOfWeek = repeatDaysOfWeek; }
    public int getCategory() { return category; }
    public void setCategory(int category) { this.category = category; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isSystemReminder() { return isSystemReminder; }
    public void setSystemReminder(boolean systemReminder) { isSystemReminder = systemReminder; }
    public long getLastTriggeredAt() { return lastTriggeredAt; }
    public void setLastTriggeredAt(long lastTriggeredAt) { this.lastTriggeredAt = lastTriggeredAt; }
    public long getSnoozedUntil() { return snoozedUntil; }
    public void setSnoozedUntil(long snoozedUntil) { this.snoozedUntil = snoozedUntil; }
    public int getFireCount() { return fireCount; }
    public void setFireCount(int fireCount) { this.fireCount = fireCount; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
