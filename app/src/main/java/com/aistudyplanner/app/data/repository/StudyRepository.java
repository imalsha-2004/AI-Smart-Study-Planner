package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.StudySessionDao;
import com.aistudyplanner.app.data.local.entity.StudySessionEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudyRepository {

    private final StudySessionDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public StudyRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).studySessionDao();
    }

    public void insert(StudySessionEntity s) { executor.execute(() -> dao.insert(s)); }
    public LiveData<List<StudySessionEntity>> getByUser(long userId) { return dao.getByUser(userId); }
    public LiveData<List<StudySessionEntity>> getByDateRange(long userId, long start, long end) {
        return dao.getByDateRange(userId, start, end);
    }
    public LiveData<Integer> getTotalMinutesInRange(long userId, long start, long end) {
        return dao.getTotalMinutesInRange(userId, start, end);
    }
    public LiveData<Integer> getTotalMinutes(long userId) { return dao.getTotalMinutes(userId); }
    public LiveData<Integer> getCountInRange(long userId, long start, long end) {
        return dao.getCountInRange(userId, start, end);
    }
}
