package com.aistudyplanner.app.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DateUtils {

    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private static final SimpleDateFormat DT_FMT = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());

    public static String formatDate(long millis) { return DATE_FMT.format(new Date(millis)); }
    public static String formatTime(long millis) { return TIME_FMT.format(new Date(millis)); }
    public static String formatDateTime(long millis) { return DT_FMT.format(new Date(millis)); }

    public static long getDaysUntil(long target) {
        return TimeUnit.MILLISECONDS.toDays(target - System.currentTimeMillis());
    }

    public static String getCountdownText(long target) {
        long diff = target - System.currentTimeMillis();
        if (diff <= 0) return "Past due";
        long days = TimeUnit.MILLISECONDS.toDays(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff) % 24;
        long mins = TimeUnit.MILLISECONDS.toMinutes(diff) % 60;
        if (days > 0) return days + "d " + hours + "h left";
        if (hours > 0) return hours + "h " + mins + "m left";
        return mins + "m left";
    }

    public static long getDayStart(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long getDayEnd(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 23); c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59); c.set(Calendar.MILLISECOND, 999);
        return c.getTimeInMillis();
    }

    public static long getWeekStart() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek());
        return getDayStart(c.getTimeInMillis());
    }

    public static long getMonthStart() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        return getDayStart(c.getTimeInMillis());
    }

    public static long getMonthEnd() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        return getDayEnd(c.getTimeInMillis());
    }
}
