package com.aistudyplanner.app.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ui.main.MainActivity;
import com.aistudyplanner.app.utils.SoundHelper;

public class PomodoroTimerService extends Service {

    private static final String CHANNEL_ID = "pomodoro_timer";
    private static final int NOTIFICATION_ID = 2001;
    public static final String ACTION_START = "com.aistudyplanner.action.START_TIMER";
    public static final String ACTION_STOP = "com.aistudyplanner.action.STOP_TIMER";
    public static final String ACTION_COMPLETE = "com.aistudyplanner.action.TIMER_COMPLETE";
    public static final String EXTRA_MODE = "extra_mode";
    public static final String EXTRA_TIME = "extra_time";

    private boolean playingAlert = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        String action = intent.getAction();
        if (ACTION_START.equals(action)) {
            String mode = intent.getStringExtra(EXTRA_MODE);
            long timeLeft = intent.getLongExtra(EXTRA_TIME, 0);
            startForeground(NOTIFICATION_ID, buildNotification(mode, timeLeft));
        } else if (ACTION_COMPLETE.equals(action)) {
            if (!playingAlert) {
                playingAlert = true;
                SoundHelper.playAlert(this);
            }
            stopForeground(STOP_FOREGROUND_DETACH);
            stopSelf();
        } else if (ACTION_STOP.equals(action)) {
            stopForeground(STOP_FOREGROUND_DETACH);
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    public static void updateNotification(Context context, String mode, long timeLeft) {
        Intent intent = new Intent(context, PomodoroTimerService.class);
        intent.setAction(ACTION_START);
        intent.putExtra(EXTRA_MODE, mode);
        intent.putExtra(EXTRA_TIME, timeLeft);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    private Notification buildNotification(String mode, long timeLeft) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long minutes = timeLeft / 60000;
        long seconds = (timeLeft % 60000) / 1000;
        String timeStr = String.format("%02d:%02d", minutes, seconds);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_timer)
                .setContentTitle(mode)
                .setContentText(timeStr + " remaining")
                .setOngoing(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    "Pomodoro Timer", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Shows active pomodoro timer");
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }
}
