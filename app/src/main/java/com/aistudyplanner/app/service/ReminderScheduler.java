package com.aistudyplanner.app.service;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.notification.ReminderAlarmReceiver;

import java.util.Calendar;

public class ReminderScheduler {

    private final Context context;
    private final AlarmManager alarmManager;

    public ReminderScheduler(Context context) {
        this.context = context.getApplicationContext();
        this.alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    public void schedule(ReminderEntity r) {
        if (alarmManager == null) return;
        long triggerTime = r.getReminderTime();
        if (triggerTime <= System.currentTimeMillis() && r.getRepeatType() == ReminderEntity.REPEAT_NONE) {
            return;
        }
        if (triggerTime <= System.currentTimeMillis()) {
            triggerTime = computeNextRepeat(r);
        }
        scheduleAt(r, triggerTime);
    }

    public void scheduleAt(ReminderEntity r, long triggerTime) {
        if (alarmManager == null || triggerTime <= System.currentTimeMillis()) return;

        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.setAction("com.aistudyplanner.REMINDER_FIRED");
        intent.putExtra("reminder_id", r.getId());
        intent.putExtra("title", r.getTitle());
        intent.putExtra("message", r.getMessage());
        intent.putExtra("repeat_type", r.getRepeatType());

        PendingIntent pi = PendingIntent.getBroadcast(context, (int) r.getId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (r.getRepeatType() != ReminderEntity.REPEAT_NONE) {
            long interval = getIntervalMillis(r);
            if (interval > 0) {
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, triggerTime, interval, pi);
                return;
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pi);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, pi);
        }
    }

    public void cancel(ReminderEntity r) {
        if (alarmManager == null) return;
        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, (int) r.getId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pi);
    }

    public static long computeNextRepeat(ReminderEntity r) {
        if (r.getRepeatType() == ReminderEntity.REPEAT_NONE) return 0;

        Calendar cal = Calendar.getInstance();
        long now = System.currentTimeMillis();

        if (r.getRepeatType() == ReminderEntity.REPEAT_DAILY) {
            cal.setTimeInMillis(r.getReminderTime());
            cal.set(Calendar.DAY_OF_YEAR, Calendar.getInstance().get(Calendar.DAY_OF_YEAR));
            if (cal.getTimeInMillis() <= now) cal.add(Calendar.DAY_OF_YEAR, 1);
            return cal.getTimeInMillis();
        }

        if (r.getRepeatType() == ReminderEntity.REPEAT_WEEKLY) {
            cal.setTimeInMillis(now);
            cal.set(Calendar.DAY_OF_WEEK, getNextDayOfWeek(r.getRepeatDaysOfWeek(), now));
            cal.set(Calendar.HOUR_OF_DAY, getHourOfDay(r.getReminderTime()));
            cal.set(Calendar.MINUTE, getMinuteOfHour(r.getReminderTime()));
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            if (cal.getTimeInMillis() <= now) cal.add(Calendar.WEEK_OF_YEAR, 1);
            return cal.getTimeInMillis();
        }

        if (r.getRepeatType() == ReminderEntity.REPEAT_MONTHLY) {
            cal.setTimeInMillis(now);
            cal.set(Calendar.DAY_OF_MONTH, Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
            cal.set(Calendar.HOUR_OF_DAY, getHourOfDay(r.getReminderTime()));
            cal.set(Calendar.MINUTE, getMinuteOfHour(r.getReminderTime()));
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            if (cal.getTimeInMillis() <= now) cal.add(Calendar.MONTH, 1);
            return cal.getTimeInMillis();
        }

        return r.getReminderTime() + r.getRepeatInterval() * 60000L;
    }

    private long getIntervalMillis(ReminderEntity r) {
        switch (r.getRepeatType()) {
            case ReminderEntity.REPEAT_DAILY: return AlarmManager.INTERVAL_DAY;
            case ReminderEntity.REPEAT_WEEKLY: return AlarmManager.INTERVAL_DAY * 7;
            case ReminderEntity.REPEAT_MONTHLY: return AlarmManager.INTERVAL_DAY * 30;
            case ReminderEntity.REPEAT_CUSTOM: return r.getRepeatInterval() * 60000L;
            default: return 0;
        }
    }

    private static int getNextDayOfWeek(int daysOfWeek, long now) {
        if (daysOfWeek == 0) return Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        int today = cal.get(Calendar.DAY_OF_WEEK);
        for (int i = 0; i < 7; i++) {
            int check = (today + i - 1) % 7 + 1;
            if ((daysOfWeek & (1 << (check - 1))) != 0) return check;
        }
        return today;
    }

    private static int getHourOfDay(long time) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(time);
        return c.get(Calendar.HOUR_OF_DAY);
    }

    private static int getMinuteOfHour(long time) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(time);
        return c.get(Calendar.MINUTE);
    }
}
