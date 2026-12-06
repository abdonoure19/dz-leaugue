package com.dzleague.app.model;

import androidx.room.Embedded;
import androidx.room.Relation;

/** Match + équipes + championnat, chargés en une requête Room. */
public class MatchDetails {
    @Embedded public Match match;

    @Relation(parentColumn = "homeTeamId", entityColumn = "id")
    public Team home;

    @Relation(parentColumn = "awayTeamId", entityColumn = "id")
    public Team away;

    @Relation(parentColumn = "championshipId", entityColumn = "id")
    public Championship championship;
}
