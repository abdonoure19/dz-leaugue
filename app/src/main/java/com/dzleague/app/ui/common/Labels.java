package com.dzleague.app.ui.common;

import android.content.Context;

import com.dzleague.app.R;
import com.dzleague.app.model.CompetitionFormat;
import com.dzleague.app.model.EventType;
import com.dzleague.app.model.MatchStatus;
import com.dzleague.app.model.Position;
import com.dzleague.app.model.RegistrationStatus;
import com.dzleague.app.model.Role;
import com.dzleague.app.model.TiebreakRule;

/** Libellés traduits des énumérations. */
public final class Labels {

    private Labels() {}

    public static String format(Context c, CompetitionFormat f) {
        if (f == null) return "";
        switch (f) {
            case KNOCKOUT: return c.getString(R.string.format_knockout);
            case GROUPS_KNOCKOUT: return c.getString(R.string.format_groups);
            default: return c.getString(R.string.format_round_robin);
        }
    }

    public static String status(Context c, MatchStatus s) {
        if (s == null) return "";
        switch (s) {
            case LIVE: return c.getString(R.string.status_live);
            case FINISHED: return c.getString(R.string.status_finished);
            case POSTPONED: return c.getString(R.string.status_postponed);
            case CANCELLED: return c.getString(R.string.status_cancelled);
            default: return c.getString(R.string.status_scheduled);
        }
    }

    public static String role(Context c, Role r) {
        if (r == null) return c.getString(R.string.role_guest);
        switch (r) {
            case ADMIN: return c.getString(R.string.role_admin);
            case ORGANIZER: return c.getString(R.string.role_organizer);
            case TEAM_MANAGER: return c.getString(R.string.role_manager);
            default: return c.getString(R.string.role_supporter);
        }
    }

    public static String position(Context c, Position p) {
        if (p == null) return "";
        switch (p) {
            case GOALKEEPER: return c.getString(R.string.pos_gk);
            case DEFENDER: return c.getString(R.string.pos_def);
            case FORWARD: return c.getString(R.string.pos_fwd);
            default: return c.getString(R.string.pos_mid);
        }
    }

    public static String registration(Context c, RegistrationStatus s) {
        if (s == null) return "";
        switch (s) {
            case APPROVED: return c.getString(R.string.reg_approved);
            case REJECTED: return c.getString(R.string.reg_rejected);
            default: return c.getString(R.string.reg_pending);
        }
    }

    public static String event(Context c, EventType t) {
        if (t == null) return "";
        switch (t) {
            case GOAL: return c.getString(R.string.ev_goal);
            case OWN_GOAL: return c.getString(R.string.ev_own_goal);
            case PENALTY_GOAL: return c.getString(R.string.ev_penalty);
            case YELLOW_CARD: return c.getString(R.string.ev_yellow);
            case RED_CARD: return c.getString(R.string.ev_red);
            default: return c.getString(R.string.ev_sub);
        }
    }

    public static String tiebreak(Context c, TiebreakRule t) {
        return c.getString(t == TiebreakRule.HEAD_TO_HEAD_FIRST ? R.string.tiebreak_h2h : R.string.tiebreak_gd);
    }

    public static String[] all(Context c, Enum<?>[] values) {
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            Enum<?> v = values[i];
            if (v instanceof CompetitionFormat) out[i] = format(c, (CompetitionFormat) v);
            else if (v instanceof Role) out[i] = role(c, (Role) v);
            else if (v instanceof Position) out[i] = position(c, (Position) v);
            else if (v instanceof EventType) out[i] = event(c, (EventType) v);
            else if (v instanceof TiebreakRule) out[i] = tiebreak(c, (TiebreakRule) v);
            else out[i] = v.name();
        }
        return out;
    }
}
