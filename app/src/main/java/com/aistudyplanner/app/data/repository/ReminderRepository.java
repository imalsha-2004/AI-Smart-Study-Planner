package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.ReminderDao;
import com.aistudyplanner.app.data.local.dao.ReminderHistoryDao;
import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.data.local.entity.ReminderHistoryEntity;
import com.aistudyplanner.app.service.ReminderScheduler;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReminderRepository {

    private final ReminderDao dao;
    private final ReminderHistoryDao historyDao;
    private final ReminderScheduler scheduler;
    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ReminderRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(context);
        this.dao = db.reminderDao();
        this.historyDao = db.reminderHistoryDao();
        this.scheduler = new ReminderScheduler(context);
    }

    public void insert(ReminderEntity r) {
        executor.execute(() -> {
            long id = dao.insert(r);
            r.setId(id);
            if (r.isActive()) scheduler.schedule(r);
        });
    }

    public void update(ReminderEntity r) {
        executor.execute(() -> {
            dao.update(r);
            if (r.isActive()) {
                scheduler.cancel(r);
                scheduler.schedule(r);
            } else {
                scheduler.cancel(r);
            }
        });
    }

    public void delete(ReminderEntity r) {
        executor.execute(() -> {
            scheduler.cancel(r);
            historyDao.deleteByReminder(r.getId());
            dao.delete(r);
        });
    }

    public void toggleActive(ReminderEntity r, boolean active) {
        executor.execute(() -> {
            r.setActive(active);
            dao.toggleActive(r.getId(), active);
            if (active) scheduler.schedule(r);
            else scheduler.cancel(r);
        });
    }

    public void snooze(ReminderEntity r, long until) {
        executor.execute(() -> {
            r.setSnoozedUntil(until);
            dao.snooze(r.getId(), until);
            scheduler.cancel(r);
            scheduler.scheduleAt(r, until);
        });
    }

    public void markFired(ReminderEntity r) {
        executor.execute(() -> dao.incrementFireCount(r.getId(), System.currentTimeMillis()));
    }

    public void rescheduleRepeating(ReminderEntity r, long nextTime) {
        executor.execute(() -> {
            dao.updateNextFire(r.getId(), nextTime);
            r.setReminderTime(nextTime);
            scheduler.schedule(r);
        });
    }

    public void addHistory(ReminderHistoryEntity entry) {
        executor.execute(() -> historyDao.insert(entry));
    }

    public void rescheduleAll() {
        executor.execute(() -> {
            List<ReminderEntity> active = dao.getAllActiveSync();
            for (ReminderEntity r : active) {
                if (r.getSnoozedUntil() > System.currentTimeMillis()) continue;
                scheduler.schedule(r);
            }
        });
    }

    public void createSystemReminder(long userId, String title, String message,
                                     long remindAt, int repeatType) {
        executor.execute(() -> {
            ReminderEntity r = new ReminderEntity(userId, title, message, remindAt);
            r.setRepeatType(repeatType);
            r.setSystemReminder(true);
            r.setCategory(ReminderEntity.CATEGORY_STUDY);
            long id = dao.insert(r);
            r.setId(id);
            scheduler.schedule(r);
        });
    }

    public LiveData<List<ReminderEntity>> getByUser(long userId) { return dao.getByUser(userId); }
    public LiveData<List<ReminderEntity>> getActive(long userId) { return dao.getActive(userId); }
    public LiveData<List<ReminderEntity>> getPending(long userId) {
        return dao.getPending(userId, System.currentTimeMillis());
    }
    public LiveData<List<ReminderEntity>> getRepeating(long userId) { return dao.getRepeating(userId); }
    public LiveData<List<ReminderEntity>> getByCategory(long userId, int cat) {
        return dao.getByCategory(userId, cat);
    }
    public LiveData<List<ReminderHistoryEntity>> getHistory(long userId) { return historyDao.getByUser(userId); }
    public LiveData<Integer> getHistoryCountByStatus(long userId, int status) {
        return historyDao.getCountByStatus(userId, status);
    }
    public ReminderEntity getByIdSync(long id) { return dao.getByIdSync(id); }
}
