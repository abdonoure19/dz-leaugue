package com.dzleague.app.ui.common;

import android.content.Context;

import com.dzleague.app.R;
import com.dzleague.app.model.Match;
import com.dzleague.app.model.MatchStatus;

/** Règles d'affichage d'un match (minute en direct, libellés). */
public final class MatchUi {

    private MatchUi() {}

    /** Minute estimée depuis le coup d'envoi réel (mi-temps de 15 min non comptée après 45'). */
    public static int liveMinute(Match m, long now) {
        long start = m.startedAt > 0 ? m.startedAt : m.kickoff;
        int elapsed = (int) ((now - start) / 60_000L) + 1;
        if (elapsed <= 45) return Math.max(1, elapsed);
        if (elapsed <= 60) return 45;              // mi-temps
        return Math.min(90, elapsed - 15);
    }

    public static String liveLabel(Context c, Match m, long now) {
        int minute = liveMinute(m, now);
        long start = m.startedAt > 0 ? m.startedAt : m.kickoff;
        int elapsed = (int) ((now - start) / 60_000L) + 1;
        if (elapsed > 45 && elapsed <= 60) return c.getString(R.string.live_halftime);
        if (elapsed - 15 > 90) return c.getString(R.string.live_minute_extra);
        return c.getString(R.string.live_minute, minute);
    }

    public static String period(Context c, Match m, long now) {
        return c.getString(liveMinute(m, now) <= 45 ? R.string.period_first : R.string.period_second);
    }

    /** Badge court affiché sur la carte d'un match non en direct. */
    public static String badge(Context c, Match m) {
        switch (m.status) {
            case FINISHED:
                return c.getString(m.resultValidated ? R.string.badge_finished : R.string.badge_to_validate);
            case POSTPONED: return c.getString(R.string.badge_postponed);
            case CANCELLED: return c.getString(R.string.badge_cancelled);
            default: return null;
        }
    }

    public static boolean isUpcoming(Match m) {
        return m.status == MatchStatus.SCHEDULED;
    }
}
