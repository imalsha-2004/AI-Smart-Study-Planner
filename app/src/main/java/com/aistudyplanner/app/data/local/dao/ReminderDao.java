package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.ReminderEntity;

import java.util.List;

@Dao
public interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ReminderEntity reminder);

    @Update
    void update(ReminderEntity reminder);

    @Delete
    void delete(ReminderEntity reminder);

    @Query("SELECT * FROM reminders WHERE user_id = :userId ORDER BY remind_at ASC")
    LiveData<List<ReminderEntity>> getByUser(long userId);

    @Query("SELECT * FROM reminders WHERE user_id = :userId AND active = 1 ORDER BY remind_at ASC")
    LiveData<List<ReminderEntity>> getActive(long userId);

    @Query("SELECT * FROM reminders WHERE user_id = :userId AND active = 1")
    List<ReminderEntity> getActiveSync(long userId);

    @Query("SELECT * FROM reminders WHERE active = 1")
    List<ReminderEntity> getAllActiveSync();

    @Query("SELECT * FROM reminders WHERE user_id = :userId AND active = 1 AND snoozed_until < :now ORDER BY remind_at ASC")
    LiveData<List<ReminderEntity>> getPending(long userId, long now);

    @Query("SELECT * FROM reminders WHERE user_id = :userId AND repeat_type > 0 AND active = 1")
    LiveData<List<ReminderEntity>> getRepeating(long userId);

    @Query("SELECT * FROM reminders WHERE user_id = :userId AND is_system_reminder = 1 AND active = 1")
    LiveData<List<ReminderEntity>> getSystemReminders(long userId);

    @Query("SELECT * FROM reminders WHERE user_id = :userId AND category = :category AND active = 1")
    LiveData<List<ReminderEntity>> getByCategory(long userId, int category);

    @Query("SELECT * FROM reminders WHERE id = :id")
    ReminderEntity getByIdSync(long id);

    @Query("UPDATE reminders SET active = :active WHERE id = :id")
    void toggleActive(long id, boolean active);

    @Query("UPDATE reminders SET snoozed_until = :until WHERE id = :id")
    void snooze(long id, long until);

    @Query("UPDATE reminders SET fire_count = fire_count + 1, last_triggered_at = :now WHERE id = :id")
    void incrementFireCount(long id, long now);

    @Query("UPDATE reminders SET remind_at = :nextTime WHERE id = :id")
    void updateNextFire(long id, long nextTime);

    @Query("DELETE FROM reminders WHERE user_id = :userId")
    void deleteAllByUser(long userId);
}
