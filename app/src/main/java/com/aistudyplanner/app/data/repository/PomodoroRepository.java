package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.PomodoroSessionDao;
import com.aistudyplanner.app.data.local.entity.PomodoroSessionEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PomodoroRepository {

    private final PomodoroSessionDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PomodoroRepository(Context context) {
        this.dao = AppDatabase.getInstance(context).pomodoroSessionDao();
    }

    public void insert(PomodoroSessionEntity s) { executor.execute(() -> dao.insert(s)); }

    public LiveData<List<PomodoroSessionEntity>> getByUser(long userId) { return dao.getByUser(userId); }

    public LiveData<List<PomodoroSessionEntity>> getByDateRange(long userId, long start, long end) {
        return dao.getByDateRange(userId, start, end);
    }

    public LiveData<List<PomodoroSessionEntity>> getByTypeAndDateRange(long userId, String type, long start, long end) {
        return dao.getByTypeAndDateRange(userId, type, start, end);
    }

    public LiveData<Integer> getPomodoroCountInRange(long userId, long start, long end) {
        return dao.getPomodoroCountInRange(userId, start, end);
    }

    public LiveData<Integer> getFocusMinutesInRange(long userId, long start, long end) {
        return dao.getFocusMinutesInRange(userId, start, end);
    }

    public LiveData<Integer> getTotalMinutesInRange(long userId, long start, long end) {
        return dao.getTotalMinutesInRange(userId, start, end);
    }

    public LiveData<Integer> getTotalMinutesAllTime(long userId) {
        return dao.getTotalMinutesAllTime(userId);
    }

    public LiveData<Integer> getTotalPomodorosAllTime(long userId) {
        return dao.getTotalPomodorosAllTime(userId);
    }

    public LiveData<Integer> getStreakDays(long userId) {
        return dao.getStreakDays(userId);
    }

    public int getTotalPomodorosSync(long userId) {
        return dao.getTotalPomodorosSync(userId);
    }
}
