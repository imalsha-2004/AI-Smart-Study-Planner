package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.AssignmentEntity;

import java.util.List;

@Dao
public interface AssignmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(AssignmentEntity assignment);

    @Update
    void update(AssignmentEntity assignment);

    @Delete
    void delete(AssignmentEntity assignment);

    @Query("SELECT * FROM assignments WHERE user_id = :userId ORDER BY due_date ASC")
    LiveData<List<AssignmentEntity>> getByUser(long userId);

    @Query("SELECT * FROM assignments WHERE id = :id")
    LiveData<AssignmentEntity> getById(long id);

    @Query("SELECT * FROM assignments WHERE user_id = :userId AND status = :status ORDER BY due_date ASC")
    LiveData<List<AssignmentEntity>> getByStatus(long userId, int status);

    @Query("SELECT * FROM assignments WHERE user_id = :userId AND due_date BETWEEN :start AND :end ORDER BY due_date ASC")
    LiveData<List<AssignmentEntity>> getByDateRange(long userId, long start, long end);

    @Query("SELECT * FROM assignments WHERE user_id = :userId AND due_date < :now AND status < 2 ORDER BY due_date ASC")
    LiveData<List<AssignmentEntity>> getOverdue(long userId, long now);

    @Query("SELECT * FROM assignments WHERE user_id = :userId AND priority = :priority ORDER BY due_date ASC")
    LiveData<List<AssignmentEntity>> getByPriority(long userId, int priority);

    @Query("UPDATE assignments SET status = :status, progress = :progress, updated_at = :now WHERE id = :id")
    void updateStatus(long id, int status, int progress, long now);

    @Query("UPDATE assignments SET submission_date = :submissionDate, status = 2, progress = 100, updated_at = :now WHERE id = :id")
    void markSubmitted(long id, long submissionDate, long now);

    @Query("UPDATE assignments SET attachment_uri = :uri, attachment_name = :name, updated_at = :now WHERE id = :id")
    void updateAttachment(long id, String uri, String name, long now);

    @Query("UPDATE assignments SET reminder_time = :time, reminder_enabled = :enabled, updated_at = :now WHERE id = :id")
    void updateReminder(long id, long time, boolean enabled, long now);

    @Query("SELECT COUNT(*) FROM assignments WHERE user_id = :userId AND status = 0")
    LiveData<Integer> getPendingCount(long userId);

    @Query("SELECT COUNT(*) FROM assignments WHERE user_id = :userId AND status = 0 AND due_date < :now")
    LiveData<Integer> getOverdueCount(long userId, long now);
}
