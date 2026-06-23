package com.aistudyplanner.app.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.main.MainActivity;

public class NotificationHelper {

    public static final String CH_REMINDER = "study_reminders";
    public static final String CH_FOCUS = "focus_timer";
    public static final String CH_EXAMS = "exam_reminders";
    public static final String CH_REMINDER_SYSTEM = "reminder_system";

    public static void createChannels(Context context) {
        NotificationManager mgr = context.getSystemService(NotificationManager.class);
        mgr.createNotificationChannel(new NotificationChannel(CH_REMINDER,
                "Study Reminders", NotificationManager.IMPORTANCE_HIGH));
        mgr.createNotificationChannel(new NotificationChannel(CH_FOCUS,
                "Focus Timer", NotificationManager.IMPORTANCE_DEFAULT));
        mgr.createNotificationChannel(new NotificationChannel(CH_EXAMS,
                "Exam Reminders", NotificationManager.IMPORTANCE_HIGH));
        mgr.createNotificationChannel(new NotificationChannel(CH_REMINDER_SYSTEM,
                "Reminder Alarms", NotificationManager.IMPORTANCE_HIGH));
    }

    public static void show(Context context, String title, String msg) {
        show(context, title, msg, 1001, CH_REMINDER);
    }

    public static void show(Context context, String title, String msg, int id, String ch) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b = new NotificationCompat.Builder(context, ch)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title).setContentText(msg)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi).setAutoCancel(true);

        context.getSystemService(NotificationManager.class).notify(id, b.build());
    }

    public static void schedule(Context context, long time, String title, String msg, int id, String ch) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent intent = new Intent(context, com.aistudyplanner.app.notification.BootReceiver.class);
        intent.setAction("com.aistudyplanner." + ch);
        intent.putExtra("title", title);
        intent.putExtra("message", msg);
        intent.putExtra("channel", ch);
        intent.putExtra("notification_id", id);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
        else am.setExact(AlarmManager.RTC_WAKEUP, time, pi);
    }

    public static void cancelScheduled(Context context, int id) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent intent = new Intent(context, com.aistudyplanner.app.notification.BootReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
}
