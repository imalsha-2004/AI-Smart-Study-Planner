package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.NoteEntity;

import java.util.List;

@Dao
public interface NoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(NoteEntity note);

    @Update
    void update(NoteEntity note);

    @Delete
    void delete(NoteEntity note);

    @Query("SELECT * FROM notes WHERE user_id = :userId ORDER BY updated_at DESC")
    LiveData<List<NoteEntity>> getByUser(long userId);

    @Query("SELECT * FROM notes WHERE id = :id")
    LiveData<NoteEntity> getById(long id);

    @Query("SELECT * FROM notes WHERE user_id = :userId AND (title LIKE '%' || :q || '%' OR content LIKE '%' || :q || '%')")
    LiveData<List<NoteEntity>> search(long userId, String q);

    @Query("SELECT COUNT(*) FROM notes WHERE user_id = :userId")
    LiveData<Integer> getCount(long userId);
}
