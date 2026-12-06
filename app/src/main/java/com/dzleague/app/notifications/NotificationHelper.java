package com.dzleague.app.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.dzleague.app.MainActivity;
import com.dzleague.app.R;
import com.dzleague.app.model.AppNotification;

/** Affichage des notifications système locales. */
public final class NotificationHelper {

    public static final String CHANNEL_MATCHES = "matches";
    public static final String EXTRA_MATCH_ID = "match_id";

    private NotificationHelper() {}

    public static void createChannels(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_MATCHES,
                context.getString(R.string.channel_matches), NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.channel_matches_desc));
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(channel);
    }

    public static boolean canPost(Context context) {
        return Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressWarnings("MissingPermission")
    public static void show(Context context, AppNotification n) {
        if (!canPost(context)) return;
        Intent intent = new Intent(context, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (n.matchId != null) intent.putExtra(EXTRA_MATCH_ID, n.matchId.longValue());
        PendingIntent pi = PendingIntent.getActivity(context, (int) n.id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_MATCHES)
                .setSmallIcon(R.drawable.ic_soccer)
                .setContentTitle(n.title)
                .setContentText(n.body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(n.body))
                .setContentIntent(pi)
                .setAutoCancel(true);
        NotificationManagerCompat.from(context).notify((int) n.id, b.build());
    }
}
