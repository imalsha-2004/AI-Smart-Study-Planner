package com.aistudyplanner.app.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.aistudyplanner.app.data.local.entity.ReminderEntity;
import com.aistudyplanner.app.data.local.entity.ReminderHistoryEntity;
import com.aistudyplanner.app.data.repository.ReminderRepository;
import com.aistudyplanner.app.service.ReminderScheduler;
import com.aistudyplanner.app.utils.NotificationHelper;

public class ReminderAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!"com.aistudyplanner.REMINDER_FIRED".equals(intent.getAction())) return;

        long reminderId = intent.getLongExtra("reminder_id", -1);
        String title = intent.getStringExtra("title");
        String message = intent.getStringExtra("message");
        int repeatType = intent.getIntExtra("repeat_type", ReminderEntity.REPEAT_NONE);

        if (reminderId == -1 || title == null || message == null) return;

        NotificationHelper.show(context, title, message, (int) reminderId,
                NotificationHelper.CH_REMINDER_SYSTEM);

        ReminderRepository repo = new ReminderRepository(context);
        repo.markFired(repo.getByIdSync(reminderId));

        repo.addHistory(new ReminderHistoryEntity(
                reminderId, 0, title, message,
                System.currentTimeMillis(), ReminderHistoryEntity.STATUS_SHOWN
        ));

        if (repeatType != ReminderEntity.REPEAT_NONE) {
            ReminderEntity r = repo.getByIdSync(reminderId);
            if (r != null) {
                long nextTime = ReminderScheduler.computeNextRepeat(r);
                repo.rescheduleRepeating(r, nextTime);
            }
        }
    }
}
