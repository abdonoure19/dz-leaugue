package com.dzleague.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.dzleague.app.AppContainer;

/** Les alarmes sont perdues au redémarrage : on les reprogramme. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        PendingResult pending = goAsync();
        AppContainer app = AppContainer.get(context);
        app.executors.io(() -> {
            try {
                app.reminders.rescheduleAllSync();
            } finally {
                pending.finish();
            }
        });
    }
}
