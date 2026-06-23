package com.aistudyplanner.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aistudyplanner.app.data.local.AppDatabase;
import com.aistudyplanner.app.data.local.dao.ExamDao;
import com.aistudyplanner.app.data.local.entity.ExamEntity;
import com.aistudyplanner.app.utils.NotificationHelper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExamRepository {

    private final ExamDao dao;
    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ExamRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dao = AppDatabase.getInstance(context).examDao();
    }

    public void insert(ExamEntity e) {
        executor.execute(() -> {
            long id = dao.insert(e);
            e.setId(id);
            scheduleReminder(e);
        });
    }

    public void update(ExamEntity e) {
        executor.execute(() -> {
            dao.update(e);
            scheduleReminder(e);
        });
    }

    public void delete(ExamEntity e) {
        executor.execute(() -> {
            cancelReminder(e);
            dao.delete(e);
        });
    }

    public void markCompleted(long id, boolean completed) {
        executor.execute(() -> dao.markCompleted(id, completed));
    }

    public void updateExam(long id, String title, String subject, long date,
                           int duration, int priority, int reminderBefore, String color) {
        executor.execute(() -> {
            ExamEntity existing = getByIdSync(id);
            if (existing != null) {
                existing.setTitle(title);
                existing.setSubject(subject);
                existing.setExamDate(date);
                existing.setDurationMinutes(duration);
                existing.setPriority(priority);
                existing.setReminderBeforeMinutes(reminderBefore);
                if (color != null) existing.setColorCode(color);
                dao.update(existing);
                scheduleReminder(existing);
            }
        });
    }

    public LiveData<List<ExamEntity>> getByUser(long userId) { return dao.getByUser(userId); }
    public LiveData<List<ExamEntity>> getUpcoming(long userId) {
        return dao.getUpcoming(userId, System.currentTimeMillis());
    }
    public LiveData<List<ExamEntity>> getUrgent(long userId) {
        long now = System.currentTimeMillis();
        long soon = now + 7 * 86400000L;
        return dao.getUrgent(userId, now, soon);
    }
    public LiveData<ExamEntity> getNearest(long userId) {
        return dao.getNearest(userId, System.currentTimeMillis());
    }
    public LiveData<List<ExamEntity>> getByPriority(long userId, int priority) {
        return dao.getByPriority(userId, priority);
    }
    public LiveData<Integer> getUpcomingCount(long userId) {
        return dao.getUpcomingCount(userId, System.currentTimeMillis());
    }

    public ExamEntity getByIdSync(long id) {
        return dao.getByIdSync(id);
    }

    public void scheduleReminder(ExamEntity e) {
        long reminderTime = e.getExamDate() - e.getReminderBeforeMinutes() * 60000L;
        if (reminderTime > System.currentTimeMillis()) {
            NotificationHelper.schedule(context, reminderTime,
                    "Exam Reminder: " + e.getTitle(),
                    e.getSubject() + " exam in " + e.getReminderBeforeMinutes() / 60 + " hours!",
                    (int) e.getId(), "exam_reminders");
            dao.markReminderScheduled(e.getId(), true);
        }
    }

    public void cancelReminder(ExamEntity e) {
        NotificationHelper.cancelScheduled(context, (int) e.getId());
        dao.markReminderScheduled(e.getId(), false);
    }
}
