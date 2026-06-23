package com.aistudyplanner.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.aistudyplanner.app.data.local.entity.UserEntity;

import java.util.List;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UserEntity user);

    @Update
    void update(UserEntity user);

    @Delete
    void delete(UserEntity user);

    @Query("SELECT * FROM users WHERE firebase_uid = :firebaseUid LIMIT 1")
    UserEntity getUserByFirebaseUid(String firebaseUid);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    UserEntity getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :id")
    LiveData<UserEntity> getUserById(long id);

    @Query("SELECT * FROM users WHERE id = :id")
    UserEntity getUserByIdSync(long id);

    @Query("SELECT * FROM users WHERE firebase_uid = :firebaseUid")
    LiveData<UserEntity> getUserByFirebaseUidLive(String firebaseUid);

    @Query("UPDATE users SET name = :name, updated_at = :now WHERE id = :id")
    void updateName(long id, String name, long now);

    @Query("UPDATE users SET avatar_url = :url, updated_at = :now WHERE id = :id")
    void updateAvatar(long id, String url, long now);

    @Query("UPDATE users SET last_login_at = :time WHERE id = :id")
    void updateLastLogin(long id, long time);

    @Query("UPDATE users SET is_email_verified = :verified WHERE id = :id")
    void updateEmailVerified(long id, boolean verified);

    @Query("UPDATE users SET password_hash = :hash, updated_at = :now WHERE id = :id")
    void updatePasswordHash(long id, String hash, long now);

    @Query("SELECT * FROM users ORDER BY last_login_at DESC")
    LiveData<List<UserEntity>> getAllUsers();

    @Query("SELECT COUNT(*) FROM users")
    LiveData<Integer> getUserCount();
}
