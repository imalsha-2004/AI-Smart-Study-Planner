package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.SubjectEntity;

import java.util.List;

@Dao
public interface SubjectDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SubjectEntity subject);

    @Update
    void update(SubjectEntity subject);

    @Delete
    void delete(SubjectEntity subject);

    @Query("SELECT * FROM subjects WHERE user_id = :userId ORDER BY priority DESC, name ASC")
    LiveData<List<SubjectEntity>> getByUser(long userId);

    @Query("SELECT * FROM subjects WHERE user_id = :userId ORDER BY priority DESC, name ASC")
    List<SubjectEntity> getByUserSync(long userId);

    @Query("SELECT * FROM subjects WHERE id = :id")
    LiveData<SubjectEntity> getById(long id);

    @Query("SELECT * FROM subjects WHERE user_id = :userId AND name = :name LIMIT 1")
    SubjectEntity getByName(long userId, String name);

    @Query("DELETE FROM subjects WHERE user_id = :userId")
    void deleteAllByUser(long userId);
}
