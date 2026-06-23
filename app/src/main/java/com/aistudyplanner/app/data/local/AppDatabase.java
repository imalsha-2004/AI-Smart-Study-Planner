package com.aistudyplanner.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.aistudyplanner.app.data.local.dao.AssignmentDao;
import com.aistudyplanner.app.data.local.dao.ExamDao;
import com.aistudyplanner.app.data.local.dao.NoteDao;
import com.aistudyplanner.app.data.local.dao.PomodoroSessionDao;
import com.aistudyplanner.app.data.local.dao.ReminderDao;
import com.aistudyplanner.app.data.local.dao.ReminderHistoryDao;
import com.aistudyplanner.app.data.local.dao.StudySessionDao;
import com.aistudyplanner.app.data.local.dao.SubjectDao;
import com.aistudyplanner.app.data.local.dao.TimetableEntryDao;
import com.aistudyplanner.app.data.local.dao.UserDao;
import com.aistudyplanner.app.data.local.entity.AssignmentEntity;
import com.aistudyplanner.app.data.local.entity.ExamEntity;
import com.aistudyplanner.app.data.local.entity.NoteEntity;
import com.aistudyplanner.app.data.local.entity.PomodoroSessionEntity;
import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.data.local.entity.ReminderHistoryEntity;
import com.aistudyplanner.app.data.local.entity.StudySessionEntity;
import com.aistudyplanner.app.data.local.entity.SubjectEntity;
import com.aistudyplanner.app.data.local.entity.TimetableEntryEntity;
import com.aistudyplanner.app.data.local.entity.UserEntity;

// Room database for AI Study Planner — 10 entities, version 6
// Uses fallbackToDestructiveMigration() — existing data is lost on version upgrades
@Database(entities = {
        UserEntity.class, AssignmentEntity.class, ExamEntity.class,
        NoteEntity.class, StudySessionEntity.class, ReminderEntity.class,
        SubjectEntity.class, TimetableEntryEntity.class, ReminderHistoryEntity.class,
        PomodoroSessionEntity.class
}, version = 6, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract AssignmentDao assignmentDao();
    public abstract ExamDao examDao();
    public abstract NoteDao noteDao();
    public abstract StudySessionDao studySessionDao();
    public abstract ReminderDao reminderDao();
    public abstract ReminderHistoryDao reminderHistoryDao();
    public abstract SubjectDao subjectDao();
    public abstract TimetableEntryDao timetableEntryDao();
    public abstract PomodoroSessionDao pomodoroSessionDao();

    private static volatile AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "study_planner_db"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return instance;
    }
}
