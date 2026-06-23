package com.aistudyplanner.app.ui.analytics;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.data.local.entity.PomodoroSessionEntity;
import com.aistudyplanner.app.data.local.entity.StudySessionEntity;
import com.aistudyplanner.app.data.repository.PomodoroRepository;
import com.aistudyplanner.app.data.repository.StudyRepository;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.utils.DateUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AnalyticsViewModel extends AndroidViewModel {

    private final StudyRepository studyRepo;
    private final PomodoroRepository pomoRepo;
    private final long userId;

    private final MutableLiveData<String> periodLabel = new MutableLiveData<>("This Week");
    private boolean isWeekly = true;

    private final MutableLiveData<List<StudySessionEntity>> sessions = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalMinutes = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> sessionCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> completedCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> completionRate = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> avgSessionMinutes = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> streakDays = new MutableLiveData<>(0);
    private final MutableLiveData<List<Integer>> chartData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> chartLabels = new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Integer> focusMinutesAllTime = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> totalPomodorosAllTime = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> focusMinutesToday = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> pomodorosToday = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> productivityScore = new MutableLiveData<>(0);

    public AnalyticsViewModel(Application app) {
        super(app);
        studyRepo = new StudyRepository(app);
        pomoRepo = new PomodoroRepository(app);
        userId = new UserRepository(app).getUserId();
        loadData();
    }

    public LiveData<String> getPeriodLabel() { return periodLabel; }
    public LiveData<List<StudySessionEntity>> getSessions() { return sessions; }
    public LiveData<Integer> getTotalMinutes() { return totalMinutes; }
    public LiveData<Integer> getSessionCount() { return sessionCount; }
    public LiveData<Integer> getCompletedCount() { return completedCount; }
    public LiveData<Integer> getCompletionRate() { return completionRate; }
    public LiveData<Integer> getAvgSessionMinutes() { return avgSessionMinutes; }
    public LiveData<Integer> getStreakDays() { return streakDays; }
    public LiveData<List<Integer>> getChartData() { return chartData; }
    public LiveData<List<String>> getChartLabels() { return chartLabels; }
    public LiveData<Integer> getFocusMinutesAllTime() { return focusMinutesAllTime; }
    public LiveData<Integer> getTotalPomodorosAllTime() { return totalPomodorosAllTime; }
    public LiveData<Integer> getFocusMinutesToday() { return focusMinutesToday; }
    public LiveData<Integer> getPomodorosToday() { return pomodorosToday; }
    public LiveData<Integer> getProductivityScore() { return productivityScore; }

    public void togglePeriod() {
        isWeekly = !isWeekly;
        periodLabel.setValue(isWeekly ? "This Week" : "This Month");
        loadData();
    }

    public void setPeriodWeekly() {
        if (!isWeekly) { isWeekly = true; periodLabel.setValue("This Week"); loadData(); }
    }

    public void setPeriodMonthly() {
        if (isWeekly) { isWeekly = false; periodLabel.setValue("This Month"); loadData(); }
    }

    public void refresh() { loadData(); }

    private void loadData() {
        long start, end;
        if (isWeekly) {
            start = DateUtils.getWeekStart();
            end = start + 7 * 86400000L;
        } else {
            start = DateUtils.getMonthStart();
            end = DateUtils.getMonthEnd();
        }

        studyRepo.getByDateRange(userId, start, end).observeForever(new androidx.lifecycle.Observer<List<StudySessionEntity>>() {
            @Override
            public void onChanged(List<StudySessionEntity> list) {
                if (list == null) list = new ArrayList<>();
                sessions.setValue(list);
                computeChartData(list, start);
                computeStats(list);
                computeProductivity(list);
                sessions.removeObserver(this);
            }
        });

        pomoRepo.getFocusMinutesAllTime(userId).observeForever(new androidx.lifecycle.Observer<Integer>() {
            @Override
            public void onChanged(Integer mins) {
                focusMinutesAllTime.setValue(mins != null ? mins : 0);
                removeObserver(this);
            }
        });

        pomoRepo.getTotalPomodorosAllTime(userId).observeForever(new androidx.lifecycle.Observer<Integer>() {
            @Override
            public void onChanged(Integer count) {
                totalPomodorosAllTime.setValue(count != null ? count : 0);
                removeObserver(this);
            }
        });

        long todayStart = DateUtils.getDayStart(System.currentTimeMillis());
        long todayEnd = DateUtils.getDayEnd(System.currentTimeMillis());

        pomoRepo.getFocusMinutesInRange(userId, todayStart, todayEnd).observeForever(new androidx.lifecycle.Observer<Integer>() {
            @Override
            public void onChanged(Integer mins) {
                focusMinutesToday.setValue(mins != null ? mins : 0);
                removeObserver(this);
            }
        });

        pomoRepo.getPomodoroCountInRange(userId, todayStart, todayEnd).observeForever(new androidx.lifecycle.Observer<Integer>() {
            @Override
            public void onChanged(Integer count) {
                pomodorosToday.setValue(count != null ? count : 0);
                removeObserver(this);
            }
        });

        pomoRepo.getStreakDays(userId).observeForever(new androidx.lifecycle.Observer<Integer>() {
            @Override
            public void onChanged(Integer days) {
                streakDays.setValue(days != null ? days : 0);
                removeObserver(this);
            }
        });
    }

    private void computeStats(List<StudySessionEntity> list) {
        int total = 0, completed = 0, totalMins = 0;
        for (StudySessionEntity s : list) {
            totalMins += s.getDurationMinutes();
            if (s.isCompleted()) completed++;
            total++;
        }
        totalMinutes.setValue(totalMins);
        sessionCount.setValue(total);
        completedCount.setValue(completed);
        completionRate.setValue(total > 0 ? completed * 100 / total : 0);
        avgSessionMinutes.setValue(total > 0 ? totalMins / total : 0);
    }

    private void computeChartData(List<StudySessionEntity> list, long periodStart) {
        if (isWeekly) {
            int[] dayMinutes = new int[7];
            String[] dayLabels = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
            for (StudySessionEntity s : list) {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(s.getStartTime());
                int day = (c.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7;
                if (day >= 0 && day < 7) dayMinutes[day] += s.getDurationMinutes();
            }
            List<Integer> data = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                data.add(dayMinutes[i]);
                labels.add(dayLabels[i]);
            }
            chartData.setValue(data);
            chartLabels.setValue(labels);
        } else {
            int daysInMonth = getDaysInMonth();
            int[] dayMinutes = new int[daysInMonth];
            for (StudySessionEntity s : list) {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(s.getStartTime());
                int day = c.get(Calendar.DAY_OF_MONTH) - 1;
                if (day >= 0 && day < daysInMonth) dayMinutes[day] += s.getDurationMinutes();
            }
            List<Integer> data = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < daysInMonth; i++) {
                data.add(dayMinutes[i]);
                labels.add(String.valueOf(i + 1));
            }
            chartData.setValue(data);
            chartLabels.setValue(labels);
        }
    }

    private void computeProductivity(List<StudySessionEntity> list) {
        if (list == null || list.isEmpty()) {
            productivityScore.setValue(0);
            return;
        }

        int total = list.size();
        int completed = 0;
        for (StudySessionEntity s : list) {
            if (s.isCompleted()) completed++;
        }
        float completionPct = (float) completed / total;

        Integer streak = streakDays.getValue();
        float streakRatio = streak != null ? Math.min(streak / 30f, 1f) : 0;

        Integer focusMins = focusMinutesAllTime.getValue();
        float focusHours = (focusMins != null ? focusMins : 0) / 60f;
        float focusRatio = Math.min(focusHours / 50f, 1f);

        Integer totPomos = totalPomodorosAllTime.getValue();
        float pomoRatio = totPomos != null ? Math.min(totPomos / 50f, 1f) : 0;

        int score = Math.round(completionPct * 30 + streakRatio * 25 + focusRatio * 25 + pomoRatio * 20);
        productivityScore.setValue(Math.min(score, 100));
    }

    private int getDaysInMonth() {
        Calendar c = Calendar.getInstance();
        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    public void setPeriodWeeklyFromView() {
        setPeriodWeekly();
    }

    public void setPeriodMonthlyFromView() {
        setPeriodMonthly();
    }
}
