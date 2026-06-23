package com.aistudyplanner.app.ui.timetable;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.ai.AiTimetableGenerator;
import com.aistudyplanner.app.data.local.entity.SubjectEntity;
import com.aistudyplanner.app.data.local.entity.TimetableEntryEntity;
import com.aistudyplanner.app.data.repository.TimetableRepository;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.utils.DateUtils;

import java.util.List;

public class TimetableViewModel extends AndroidViewModel {

    private final TimetableRepository repo;
    private final long userId;
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public TimetableViewModel(Application app) {
        super(app);
        repo = new TimetableRepository(app);
        userId = new UserRepository(app).getUserId();
    }

    public LiveData<List<TimetableEntryEntity>> getTodayEntries() {
        long today = DateUtils.getDayStart(System.currentTimeMillis());
        return repo.getByDate(userId, today);
    }

    public LiveData<List<TimetableEntryEntity>> getWeekEntries() {
        long start = DateUtils.getWeekStart();
        long end = start + 7 * 86400000L;
        return repo.getByDateRange(userId, start, end);
    }

    public LiveData<List<SubjectEntity>> getSubjects() {
        return repo.getSubjects(userId);
    }

    public LiveData<Integer> getCompletedCount() {
        long start = DateUtils.getWeekStart();
        long end = start + 7 * 86400000L;
        return repo.getCompletedCount(userId, start, end);
    }

    public LiveData<Integer> getTotalCount() {
        long start = DateUtils.getWeekStart();
        long end = start + 7 * 86400000L;
        return repo.getTotalCount(userId, start, end);
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public void generateWithAI(List<SubjectEntity> subjects, int dailyHours) {
        new Thread(() -> {
            repo.clearDay(userId, DateUtils.getDayStart(System.currentTimeMillis()));
            List<TimetableEntryEntity> plans = AiTimetableGenerator.generateWeekly(
                    userId, subjects, dailyHours, 8
            );
            repo.insertAllEntries(plans);
            message.postValue("AI timetable generated for " + plans.size() + " sessions!");
        }).start();
    }

    public void toggleComplete(long entryId, boolean completed) {
        repo.markCompleted(entryId, completed);
    }
}
