package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aistudyplanner.app.data.local.entity.ReminderHistoryEntity;

import java.util.List;

@Dao
public interface ReminderHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ReminderHistoryEntity entry);

    @Delete
    void delete(ReminderHistoryEntity entry);

    @Query("SELECT * FROM reminder_history WHERE user_id = :userId ORDER BY triggered_at DESC")
    LiveData<List<ReminderHistoryEntity>> getByUser(long userId);

    @Query("SELECT * FROM reminder_history WHERE reminder_id = :reminderId ORDER BY triggered_at DESC")
    LiveData<List<ReminderHistoryEntity>> getByReminder(long reminderId);

    @Query("SELECT * FROM reminder_history WHERE user_id = :userId AND triggered_at BETWEEN :start AND :end ORDER BY triggered_at DESC")
    LiveData<List<ReminderHistoryEntity>> getByDateRange(long userId, long start, long end);

    @Query("SELECT COUNT(*) FROM reminder_history WHERE user_id = :userId AND status = :status")
    LiveData<Integer> getCountByStatus(long userId, int status);

    @Query("DELETE FROM reminder_history WHERE user_id = :userId")
    void deleteAllByUser(long userId);

    @Query("DELETE FROM reminder_history WHERE reminder_id = :reminderId")
    void deleteByReminder(long reminderId);
}
