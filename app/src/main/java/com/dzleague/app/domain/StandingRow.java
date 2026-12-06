package com.dzleague.app.domain;

/** Ligne de classement. */
public final class StandingRow {
    public final long teamId;
    public int rank;
    public int played, won, drawn, lost, goalsFor, goalsAgainst, points;
    /** 5 derniers résultats, du plus ancien au plus récent : V, N ou D. */
    public final StringBuilder form = new StringBuilder();

    public StandingRow(long teamId) {
        this.teamId = teamId;
    }

    public int goalDifference() {
        return goalsFor - goalsAgainst;
    }

    void addForm(char c) {
        form.append(c);
        if (form.length() > 5) form.deleteCharAt(0);
    }
}
