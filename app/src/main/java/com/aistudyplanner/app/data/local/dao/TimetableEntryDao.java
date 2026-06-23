package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.TimetableEntryEntity;

import java.util.List;

@Dao
public interface TimetableEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TimetableEntryEntity entry);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<TimetableEntryEntity> entries);

    @Update
    void update(TimetableEntryEntity entry);

    @Delete
    void delete(TimetableEntryEntity entry);

    @Query("SELECT * FROM timetable_entries WHERE user_id = :userId ORDER BY date ASC, start_time ASC")
    LiveData<List<TimetableEntryEntity>> getByUser(long userId);

    @Query("SELECT * FROM timetable_entries WHERE id = :id")
    LiveData<TimetableEntryEntity> getById(long id);

    @Query("SELECT * FROM timetable_entries WHERE user_id = :userId AND date = :date ORDER BY start_time ASC")
    LiveData<List<TimetableEntryEntity>> getByDate(long userId, long date);

    @Query("SELECT * FROM timetable_entries WHERE user_id = :userId AND date BETWEEN :start AND :end ORDER BY start_time ASC")
    LiveData<List<TimetableEntryEntity>> getByDateRange(long userId, long start, long end);

    @Query("UPDATE timetable_entries SET is_completed = :completed WHERE id = :id")
    void markCompleted(long id, boolean completed);

    @Query("DELETE FROM timetable_entries WHERE user_id = :userId AND date = :date")
    void deleteAllForDay(long userId, long date);

    @Query("SELECT COUNT(*) FROM timetable_entries WHERE user_id = :userId AND is_completed = 1 AND date BETWEEN :start AND :end")
    LiveData<Integer> getCompletedCount(long userId, long start, long end);

    @Query("SELECT COUNT(*) FROM timetable_entries WHERE user_id = :userId AND date BETWEEN :start AND :end")
    LiveData<Integer> getTotalCount(long userId, long start, long end);
}
