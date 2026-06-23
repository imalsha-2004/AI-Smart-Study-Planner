package com.aistudyplanner.app.ui.timer;

import android.app.Application;
import android.content.Intent;
import android.os.Build;
import android.os.CountDownTimer;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.aistudyplanner.app.data.local.entity.PomodoroSessionEntity;
import com.aistudyplanner.app.data.repository.PomodoroRepository;
import com.aistudyplanner.app.data.repository.UserRepository;
import com.aistudyplanner.app.service.PomodoroTimerService;
import com.aistudyplanner.app.utils.DateUtils;

import java.util.List;

public class FocusTimerViewModel extends AndroidViewModel {

    public enum TimerMode { FOCUS, SHORT_BREAK, LONG_BREAK, CUSTOM }
    public enum TimerState { IDLE, RUNNING, PAUSED, FINISHED }

    private static final int FOCUS_MINUTES = 25;
    private static final int SHORT_BREAK_MINUTES = 5;
    private static final int LONG_BREAK_MINUTES = 15;

    private final PomodoroRepository pomoRepo;
    private final long userId;

    private final MutableLiveData<TimerMode> mode = new MutableLiveData<>(TimerMode.FOCUS);
    private final MutableLiveData<TimerState> state = new MutableLiveData<>(TimerState.IDLE);
    private final MutableLiveData<Long> remainingMillis = new MutableLiveData<>((long) FOCUS_MINUTES * 60 * 1000);
    private final MutableLiveData<Integer> pomodoroCount = new MutableLiveData<>(0);
    private final MutableLiveData<String> soundTrigger = new MutableLiveData<>(null);

    private CountDownTimer timer;
    private long totalMillis;
    private int completedPomodoros = 0;
    private long sessionStartTime;
    private long customMinutes = 0;
    private boolean sessionSaved = false;
    private long lastNotificationUpdate = 0;

    public FocusTimerViewModel(Application app) {
        super(app);
        pomoRepo = new PomodoroRepository(app);
        userId = new UserRepository(app).getUserId();
        loadCompletedCount();
    }

    public LiveData<TimerMode> getMode() { return mode; }
    public LiveData<TimerState> getState() { return state; }
    public LiveData<Long> getRemainingMillis() { return remainingMillis; }
    public LiveData<Integer> getPomodoroCount() { return pomodoroCount; }
    public LiveData<String> getSoundTrigger() { return soundTrigger; }

    public LiveData<List<PomodoroSessionEntity>> getTodaySessions() {
        long start = DateUtils.getDayStart(System.currentTimeMillis());
        long end = DateUtils.getDayEnd(System.currentTimeMillis());
        return pomoRepo.getByDateRange(userId, start, end);
    }

    public LiveData<Integer> getTodayFocusMinutes() {
        long start = DateUtils.getDayStart(System.currentTimeMillis());
        long end = DateUtils.getDayEnd(System.currentTimeMillis());
        return pomoRepo.getFocusMinutesInRange(userId, start, end);
    }

    public LiveData<Integer> getTodayPomodoros() {
        long start = DateUtils.getDayStart(System.currentTimeMillis());
        long end = DateUtils.getDayEnd(System.currentTimeMillis());
        return pomoRepo.getPomodoroCountInRange(userId, start, end);
    }

    public LiveData<Integer> getTotalMinutesAllTime() {
        return pomoRepo.getTotalMinutesAllTime(userId);
    }

    public LiveData<Integer> getTotalPomodorosAllTime() {
        return pomoRepo.getTotalPomodorosAllTime(userId);
    }

    public LiveData<Integer> getStreakDays() {
        return pomoRepo.getStreakDays(userId);
    }

    public void setMode(TimerMode newMode) {
        if (state.getValue() == TimerState.RUNNING) return;
        mode.setValue(newMode);
        switch (newMode) {
            case FOCUS: totalMillis = FOCUS_MINUTES * 60 * 1000L; break;
            case SHORT_BREAK: totalMillis = SHORT_BREAK_MINUTES * 60 * 1000L; break;
            case LONG_BREAK: totalMillis = LONG_BREAK_MINUTES * 60 * 1000L; break;
            case CUSTOM:
                if (customMinutes > 0) totalMillis = customMinutes * 60 * 1000L;
                else totalMillis = FOCUS_MINUTES * 60 * 1000L;
                break;
        }
        remainingMillis.setValue(totalMillis);
        state.setValue(TimerState.IDLE);
    }

    public void setCustomMinutes(int minutes) {
        if (minutes < 1) minutes = 1;
        if (minutes > 120) minutes = 120;
        customMinutes = minutes;
        if (mode.getValue() == TimerMode.CUSTOM) {
            totalMillis = customMinutes * 60 * 1000L;
            remainingMillis.setValue(totalMillis);
            state.setValue(TimerState.IDLE);
        }
    }

    public void startPause() {
        TimerState s = state.getValue();
        if (s == TimerState.IDLE || s == TimerState.FINISHED) {
            startTimer();
        } else if (s == TimerState.RUNNING) {
            pauseTimer();
        } else if (s == TimerState.PAUSED) {
            resumeTimer();
        }
    }

    public void stop() {
        if (timer != null) timer.cancel();
        state.setValue(TimerState.IDLE);
        remainingMillis.setValue(totalMillis);
        sessionSaved = false;
        stopService();
    }

    private void startTimer() {
        sessionStartTime = System.currentTimeMillis();
        sessionSaved = false;
        state.setValue(TimerState.RUNNING);
        long millis = remainingMillis.getValue() != null ? remainingMillis.getValue() : totalMillis;
        createTimer(millis);
        startService();
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        state.setValue(TimerState.PAUSED);
        stopService();
    }

    private void resumeTimer() {
        state.setValue(TimerState.RUNNING);
        long millis = remainingMillis.getValue() != null ? remainingMillis.getValue() : totalMillis;
        createTimer(millis);
        startService();
    }

    private void createTimer(long millis) {
        timer = new CountDownTimer(millis, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis.setValue(millisUntilFinished);
                long now = System.currentTimeMillis();
                if (now - lastNotificationUpdate > 1000) {
                    lastNotificationUpdate = now;
                    updateServiceNotification();
                }
            }

            @Override
            public void onFinish() {
                state.setValue(TimerState.FINISHED);
                remainingMillis.setValue(0L);

                if (mode.getValue() == TimerMode.FOCUS) {
                    completedPomodoros++;
                    pomodoroCount.setValue(completedPomodoros);
                    saveSession();
                }
                soundTrigger.setValue("play");
                completeService();
            }
        }.start();
    }

    private void saveSession() {
        if (sessionSaved) return;
        sessionSaved = true;
        long endTime = System.currentTimeMillis();
        int actualMinutes = (int) ((endTime - sessionStartTime) / 60000);
        if (actualMinutes < 1) actualMinutes = 1;
        PomodoroSessionEntity session = new PomodoroSessionEntity(
                userId, "FOCUS", (int) (totalMillis / 60000),
                actualMinutes, sessionStartTime, endTime
        );
        pomoRepo.insert(session);
    }

    private void loadCompletedCount() {
        new Thread(() -> {
            int count = pomoRepo.getTotalPomodorosSync(userId);
            completedPomodoros = count;
            pomodoroCount.postValue(completedPomodoros);
        }).start();
    }

    private void startService() {
        try {
            Intent intent = new Intent(getApplication(), PomodoroTimerService.class);
            intent.setAction(PomodoroTimerService.ACTION_START);
            intent.putExtra(PomodoroTimerService.EXTRA_MODE, mode.getValue().name());
            intent.putExtra(PomodoroTimerService.EXTRA_TIME,
                    remainingMillis.getValue() != null ? remainingMillis.getValue() : totalMillis);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getApplication().startForegroundService(intent);
            } else {
                getApplication().startService(intent);
            }
        } catch (Exception ignored) {}
    }

    private void stopService() {
        try {
            Intent intent = new Intent(getApplication(), PomodoroTimerService.class);
            intent.setAction(PomodoroTimerService.ACTION_STOP);
            getApplication().startService(intent);
        } catch (Exception ignored) {}
    }

    private void updateServiceNotification() {
        PomodoroTimerService.updateNotification(
                getApplication(),
                mode.getValue() != null ? mode.getValue().name() : "FOCUS",
                remainingMillis.getValue() != null ? remainingMillis.getValue() : 0
        );
    }

    private void completeService() {
        try {
            Intent intent = new Intent(getApplication(), PomodoroTimerService.class);
            intent.setAction(PomodoroTimerService.ACTION_COMPLETE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getApplication().startForegroundService(intent);
            } else {
                getApplication().startService(intent);
            }
        } catch (Exception ignored) {}
    }

    public void dismissSound() {
        soundTrigger.setValue(null);
    }

    public boolean isBreakMode() {
        TimerMode m = mode.getValue();
        return m == TimerMode.SHORT_BREAK || m == TimerMode.LONG_BREAK;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (timer != null) timer.cancel();
        stopService();
    }
}
