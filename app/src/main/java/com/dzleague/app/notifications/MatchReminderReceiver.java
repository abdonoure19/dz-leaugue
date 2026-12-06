package com.dzleague.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.dzleague.app.AppContainer;
import com.dzleague.app.R;
import com.dzleague.app.model.Match;
import com.dzleague.app.model.MatchStatus;
import com.dzleague.app.model.NotificationType;
import com.dzleague.app.model.Team;

import java.text.DateFormat;
import java.util.Date;

/** Déclenché par l'alarme de rappel : publie « match bientôt ». */
public class MatchReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        long matchId = intent.getLongExtra(ReminderScheduler.EXTRA_MATCH_ID, 0);
        if (matchId == 0) return;
        PendingResult pending = goAsync();
        AppContainer app = AppContainer.get(context);
        app.executors.io(() -> {
            try {
                Match m = app.db.matches().get(matchId);
                if (m == null || m.status != MatchStatus.SCHEDULED) return;
                // alarme périmée : favori retiré ou match reprogrammé depuis
                long expected = m.kickoff - app.settings.reminderMinutes() * 60_000L;
                if (Math.abs(System.currentTimeMillis() - expected) > 30 * 60_000L) return;
                if (!app.favorites.concernsFavorites(m.id, m.championshipId, m.homeTeamId, m.awayTeamId)) return;
                Team h = app.db.teams().get(m.homeTeamId);
                Team a = app.db.teams().get(m.awayTeamId);
                String time = DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(m.kickoff));
                app.notifications.publish(NotificationType.REMINDER, context.getString(R.string.notif_reminder),
                        (h == null ? "?" : h.name) + " - " + (a == null ? "?" : a.name) + " • " + time + " • " + m.stadium,
                        m.id);
            } finally {
                pending.finish();
            }
        });
    }
}
