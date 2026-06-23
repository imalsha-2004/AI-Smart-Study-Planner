package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aistudyplanner.app.data.local.entity.StudySessionEntity;

import java.util.List;

@Dao
public interface StudySessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(StudySessionEntity session);

    @Delete
    void delete(StudySessionEntity session);

    @Query("SELECT * FROM study_sessions WHERE user_id = :userId ORDER BY start_time DESC")
    LiveData<List<StudySessionEntity>> getByUser(long userId);

    @Query("SELECT * FROM study_sessions WHERE user_id = :userId AND start_time BETWEEN :start AND :end ORDER BY start_time ASC")
    LiveData<List<StudySessionEntity>> getByDateRange(long userId, long start, long end);

    @Query("SELECT SUM(duration_min) FROM study_sessions WHERE user_id = :userId AND start_time BETWEEN :start AND :end")
    LiveData<Integer> getTotalMinutesInRange(long userId, long start, long end);

    @Query("SELECT SUM(duration_min) FROM study_sessions WHERE user_id = :userId")
    LiveData<Integer> getTotalMinutes(long userId);

    @Query("SELECT COUNT(*) FROM study_sessions WHERE user_id = :userId AND start_time BETWEEN :start AND :end")
    LiveData<Integer> getCountInRange(long userId, long start, long end);
}
