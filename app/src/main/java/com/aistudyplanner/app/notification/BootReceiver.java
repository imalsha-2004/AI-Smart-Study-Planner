package com.aistudyplanner.app.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.aistudyplanner.app.data.repository.ReminderRepository;
import com.aistudyplanner.app.utils.NotificationHelper;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            NotificationHelper.createChannels(context);
            new ReminderRepository(context).rescheduleAll();
            return;
        }

        if (action != null && action.startsWith("com.aistudyplanner.")) {
            String title = intent.getStringExtra("title");
            String msg = intent.getStringExtra("message");
            String channel = intent.getStringExtra("channel");
            int notifId = intent.getIntExtra("notification_id", 1001);
            if (title != null && msg != null) {
                if (channel == null) channel = NotificationHelper.CH_REMINDER;
                NotificationHelper.show(context, title, msg, notifId, channel);
            }
        }
    }
}
