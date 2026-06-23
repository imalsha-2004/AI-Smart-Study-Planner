package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.SubjectDao;
import com.aistudyplanner.app.data.local.dao.TimetableEntryDao;
import com.aistudyplanner.app.data.local.entity.SubjectEntity;
import com.aistudyplanner.app.data.local.entity.TimetableEntryEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TimetableRepository {

    private final TimetableEntryDao entryDao;
    private final SubjectDao subjectDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public TimetableRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.entryDao = db.timetableEntryDao();
        this.subjectDao = db.subjectDao();
    }

    public void insertEntry(TimetableEntryEntity e) { executor.execute(() -> entryDao.insert(e)); }
    public void updateEntry(TimetableEntryEntity e) { executor.execute(() -> entryDao.update(e)); }
    public void deleteEntry(TimetableEntryEntity e) { executor.execute(() -> entryDao.delete(e)); }
    public void markCompleted(long id, boolean completed) {
        executor.execute(() -> entryDao.markCompleted(id, completed));
    }

    public void insertAllEntries(List<TimetableEntryEntity> list) {
        executor.execute(() -> entryDao.insertAll(list));
    }

    public LiveData<List<TimetableEntryEntity>> getByDate(long userId, long date) {
        return entryDao.getByDate(userId, date);
    }
    public LiveData<List<TimetableEntryEntity>> getByDateRange(long userId, long start, long end) {
        return entryDao.getByDateRange(userId, start, end);
    }
    public LiveData<List<TimetableEntryEntity>> getByUser(long userId) {
        return entryDao.getByUser(userId);
    }
    public LiveData<Integer> getCompletedCount(long userId, long start, long end) {
        return entryDao.getCompletedCount(userId, start, end);
    }
    public LiveData<Integer> getTotalCount(long userId, long start, long end) {
        return entryDao.getTotalCount(userId, start, end);
    }

    public void insertSubject(SubjectEntity s) { executor.execute(() -> subjectDao.insert(s)); }
    public void updateSubject(SubjectEntity s) { executor.execute(() -> subjectDao.update(s)); }
    public void deleteSubject(SubjectEntity s) { executor.execute(() -> subjectDao.delete(s)); }
    public LiveData<List<SubjectEntity>> getSubjects(long userId) { return subjectDao.getByUser(userId); }
    public List<SubjectEntity> getSubjectsSync(long userId) { return subjectDao.getByUserSync(userId); }

    public void clearDay(long userId, long date) {
        executor.execute(() -> entryDao.deleteAllForDay(userId, date));
    }
}
