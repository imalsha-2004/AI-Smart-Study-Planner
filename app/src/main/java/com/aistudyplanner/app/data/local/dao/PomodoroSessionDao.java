package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aistudyplanner.app.data.local.entity.PomodoroSessionEntity;

import java.util.List;

@Dao
public interface PomodoroSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PomodoroSessionEntity session);

    @Delete
    void delete(PomodoroSessionEntity session);

    @Query("SELECT * FROM pomodoro_sessions WHERE user_id = :userId ORDER BY start_time DESC")
    LiveData<List<PomodoroSessionEntity>> getByUser(long userId);

    @Query("SELECT * FROM pomodoro_sessions WHERE user_id = :userId AND start_time BETWEEN :start AND :end ORDER BY start_time ASC")
    LiveData<List<PomodoroSessionEntity>> getByDateRange(long userId, long start, long end);

    @Query("SELECT * FROM pomodoro_sessions WHERE user_id = :userId AND type = :type AND start_time BETWEEN :start AND :end ORDER BY start_time ASC")
    LiveData<List<PomodoroSessionEntity>> getByTypeAndDateRange(long userId, String type, long start, long end);

    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE user_id = :userId AND type = 'FOCUS' AND start_time BETWEEN :start AND :end")
    LiveData<Integer> getPomodoroCountInRange(long userId, long start, long end);

    @Query("SELECT SUM(actual_min) FROM pomodoro_sessions WHERE user_id = :userId AND type = 'FOCUS' AND start_time BETWEEN :start AND :end")
    LiveData<Integer> getFocusMinutesInRange(long userId, long start, long end);

    @Query("SELECT SUM(actual_min) FROM pomodoro_sessions WHERE user_id = :userId AND start_time BETWEEN :start AND :end")
    LiveData<Integer> getTotalMinutesInRange(long userId, long start, long end);

    @Query("SELECT SUM(actual_min) FROM pomodoro_sessions WHERE user_id = :userId")
    LiveData<Integer> getTotalMinutesAllTime(long userId);

    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE user_id = :userId AND type = 'FOCUS'")
    LiveData<Integer> getTotalPomodorosAllTime(long userId);

    @Query("SELECT COUNT(*) FROM pomodoro_sessions WHERE user_id = :userId AND type = 'FOCUS'")
    int getTotalPomodorosSync(long userId);

    @Query("SELECT COUNT(DISTINCT CAST(start_time / 86400000 AS INTEGER)) FROM pomodoro_sessions WHERE user_id = :userId AND type = 'FOCUS'")
    LiveData<Integer> getStreakDays(long userId);
}
