package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.AssignmentDao;
import com.aistudyplanner.app.data.local.entity.AssignmentEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AssignmentRepository {

    private final AssignmentDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AssignmentRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).assignmentDao();
    }

    public void insert(AssignmentEntity a) { executor.execute(() -> dao.insert(a)); }
    public void update(AssignmentEntity a) { executor.execute(() -> dao.update(a)); }
    public void delete(AssignmentEntity a) { executor.execute(() -> dao.delete(a)); }

    public LiveData<List<AssignmentEntity>> getByUser(long userId) { return dao.getByUser(userId); }
    public LiveData<List<AssignmentEntity>> getByStatus(long userId, int status) { return dao.getByStatus(userId, status); }
    public LiveData<List<AssignmentEntity>> getByDateRange(long userId, long start, long end) { return dao.getByDateRange(userId, start, end); }
    public LiveData<List<AssignmentEntity>> getOverdue(long userId) { return dao.getOverdue(userId, System.currentTimeMillis()); }
    public LiveData<Integer> getPendingCount(long userId) { return dao.getPendingCount(userId); }

    public void updateStatus(long id, int status, int progress) {
        executor.execute(() -> dao.updateStatus(id, status, progress, System.currentTimeMillis()));
    }

    public void markSubmitted(long id, long submissionDate) {
        executor.execute(() -> dao.markSubmitted(id, submissionDate, System.currentTimeMillis()));
    }

    public void updateAttachment(long id, String uri, String name) {
        executor.execute(() -> dao.updateAttachment(id, uri, name, System.currentTimeMillis()));
    }

    public void updateReminder(long id, long time, boolean enabled) {
        executor.execute(() -> dao.updateReminder(id, time, enabled, System.currentTimeMillis()));
    }
}
