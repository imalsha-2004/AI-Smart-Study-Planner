package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.ExamEntity;

import java.util.List;

@Dao
public interface ExamDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ExamEntity exam);

    @Update
    void update(ExamEntity exam);

    @Delete
    void delete(ExamEntity exam);

    @Query("SELECT * FROM exams WHERE id = :id")
    ExamEntity getByIdSync(long id);

    @Query("SELECT * FROM exams WHERE user_id = :userId ORDER BY exam_date ASC")
    LiveData<List<ExamEntity>> getByUser(long userId);

    @Query("SELECT * FROM exams WHERE id = :id")
    LiveData<ExamEntity> getById(long id);

    @Query("SELECT * FROM exams WHERE user_id = :userId AND exam_date > :now ORDER BY exam_date ASC")
    LiveData<List<ExamEntity>> getUpcoming(long userId, long now);

    @Query("SELECT * FROM exams WHERE user_id = :userId AND exam_date > :now AND exam_date <= :soon ORDER BY exam_date ASC")
    LiveData<List<ExamEntity>> getUrgent(long userId, long now, long soon);

    @Query("SELECT * FROM exams WHERE user_id = :userId AND exam_date > :now ORDER BY exam_date ASC LIMIT 1")
    LiveData<ExamEntity> getNearest(long userId, long now);

    @Query("SELECT * FROM exams WHERE user_id = :userId AND priority = :priority ORDER BY exam_date ASC")
    LiveData<List<ExamEntity>> getByPriority(long userId, int priority);

    @Query("SELECT COUNT(*) FROM exams WHERE user_id = :userId AND exam_date > :now")
    LiveData<Integer> getUpcomingCount(long userId, long now);

    @Query("UPDATE exams SET is_completed = :completed WHERE id = :id")
    void markCompleted(long id, boolean completed);

    @Query("UPDATE exams SET reminder_scheduled = :scheduled WHERE id = :id")
    void markReminderScheduled(long id, boolean scheduled);
}
