package com.dzleague.app.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.dzleague.app.AppContainer;
import com.dzleague.app.model.Favorite;
import com.dzleague.app.model.Match;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rappels locaux des prochains matchs des favoris (AlarmManager inexact : aucune permission
 * d'alarme exacte requise ; le rappel peut être différé de quelques minutes par le système).
 */
public class ReminderScheduler {

    static final String EXTRA_MATCH_ID = "match_id";
    private static final int MAX_REMINDERS = 30;

    private final AppContainer app;
    private final Set<Long> scheduled = new HashSet<>();

    public ReminderScheduler(AppContainer app) {
        this.app = app;
    }

    /** Thread disque. Annule puis reprogramme les rappels des matchs favoris à venir. */
    public synchronized void rescheduleAllSync() {
        Context context = app.context;
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        for (Long id : scheduled) am.cancel(pendingIntent(context, id));
        scheduled.clear();
        if (!app.settings.notificationsEnabled()) return;

        Set<Long> teams = new HashSet<>();
        Set<Long> matches = new HashSet<>();
        Set<Long> championships = new HashSet<>();
        for (Favorite f : app.db.favorites().getAll()) {
            switch (f.type) {
                case TEAM: teams.add(f.refId); break;
                case MATCH: matches.add(f.refId); break;
                case CHAMPIONSHIP: championships.add(f.refId); break;
                default: break;
            }
        }
        if (teams.isEmpty() && matches.isEmpty() && championships.isEmpty()) return;
        long now = System.currentTimeMillis();
        long lead = app.settings.reminderMinutes() * 60_000L;
        List<Match> upcoming = app.db.matches().getUpcoming(now);
        for (Match m : upcoming) {
            if (scheduled.size() >= MAX_REMINDERS) break;
            boolean fav = matches.contains(m.id) || teams.contains(m.homeTeamId) || teams.contains(m.awayTeamId)
                    || championships.contains(m.championshipId);
            long at = m.kickoff - lead;
            if (!fav || at <= now) continue;
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent(context, m.id));
            scheduled.add(m.id);
        }
    }

    private static PendingIntent pendingIntent(Context context, long matchId) {
        Intent intent = new Intent(context, MatchReminderReceiver.class).putExtra(EXTRA_MATCH_ID, matchId);
        return PendingIntent.getBroadcast(context, (int) matchId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
