package com.aistudyplanner.app.ui.exam;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.data.local.entity.ExamEntity;
import com.aistudyplanner.app.data.repository.ExamRepository;
import com.aistudyplanner.app.data.repository.UserRepository;

import java.util.List;

public class ExamViewModel extends AndroidViewModel {

    private final ExamRepository repo;
    private final long userId;
    private final LiveData<List<ExamEntity>> exams;
    private final MutableLiveData<ExamEntity> nearestUrgent = new MutableLiveData<>();

    public ExamViewModel(Application app) {
        super(app);
        repo = new ExamRepository(app);
        userId = new UserRepository(app).getUserId();
        exams = repo.getByUser(userId);

        repo.getUrgent(userId).observeForever(urgent -> {
            if (urgent != null && !urgent.isEmpty()) {
                long now = System.currentTimeMillis();
                ExamEntity nearest = null;
                long nearestDiff = Long.MAX_VALUE;
                for (ExamEntity e : urgent) {
                    long diff = e.getExamDate() - now;
                    if (diff < nearestDiff) {
                        nearestDiff = diff;
                        nearest = e;
                    }
                }
                nearestUrgent.setValue(nearest);
            } else {
                nearestUrgent.setValue(null);
            }
        });
    }

    public LiveData<List<ExamEntity>> getExams() { return exams; }
    public LiveData<ExamEntity> getNearestUrgent() { return nearestUrgent; }

    public void addExam(String title, String subject, long date, int duration,
                        int priority, int reminderBefore, String color) {
        ExamEntity e = new ExamEntity(userId, title, subject, date, duration);
        e.setPriority(priority);
        e.setReminderBeforeMinutes(reminderBefore);
        if (color != null) e.setColorCode(color);
        repo.insert(e);
    }

    public void updateExam(long id, String title, String subject, long date,
                           int duration, int priority, int reminderBefore, String color) {
        repo.updateExam(id, title, subject, date, duration, priority, reminderBefore, color);
    }

    public void deleteExam(ExamEntity e) {
        repo.delete(e);
    }

    public void markCompleted(long id, boolean completed) {
        repo.markCompleted(id, completed);
    }

    public void addToCalendar(Context context, ExamEntity e) {
        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, e.getTitle())
                .putExtra(CalendarContract.Events.DESCRIPTION,
                        e.getSubject() + "\nDuration: " + e.getDurationMinutes() + " min")
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, e.getExamDate())
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME,
                        e.getExamDate() + e.getDurationMinutes() * 60000L);
        if (e.getLocation() != null && !e.getLocation().isEmpty()) {
            intent.putExtra(CalendarContract.Events.EVENT_LOCATION, e.getLocation());
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        }
    }
}
