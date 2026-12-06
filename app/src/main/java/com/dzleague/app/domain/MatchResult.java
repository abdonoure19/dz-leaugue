package com.dzleague.app.domain;

/** Résultat validé utilisé pour le calcul des classements (indépendant de Room). */
public final class MatchResult {
    public final long homeId;
    public final long awayId;
    public final int homeGoals;
    public final int awayGoals;

    public MatchResult(long homeId, long awayId, int homeGoals, int awayGoals) {
        this.homeId = homeId;
        this.awayId = awayId;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
    }

    boolean involves(long teamId) {
        return homeId == teamId || awayId == teamId;
    }
}
