package com.dzleague.app.domain;

/** Statistiques individuelles agrégées. */
public final class PlayerStat {
    public final long playerId;
    public long teamId;
    public int goals, penalties, ownGoals, yellow, red, appearances;

    public PlayerStat(long playerId) {
        this.playerId = playerId;
    }
}
