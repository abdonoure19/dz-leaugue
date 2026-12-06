package com.dzleague.app.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Championnat / compétition rattaché(e) à une ligue, pour une saison et une catégorie. */
@Entity(tableName = "championships",
        foreignKeys = @ForeignKey(entity = League.class, parentColumns = "id",
                childColumns = "leagueId", onDelete = ForeignKey.CASCADE),
        indices = @Index("leagueId"))
public class Championship {
    @PrimaryKey(autoGenerate = true) public long id;
    public long leagueId;
    public String name;
    public String season;      // ex : 2025-2026
    public String category;    // ex : Seniors, U19
    public CompetitionFormat format = CompetitionFormat.ROUND_ROBIN;
    public long startDate;     // epoch millis
    public long endDate;
    public String rules;       // règlement (texte libre)
    public int pointsWin = 3;
    public int pointsDraw = 1;
    public int pointsLoss = 0;
    public TiebreakRule tiebreak = TiebreakRule.GOAL_DIFFERENCE_FIRST;
    public int groupCount = 2;          // format groupes
    public int qualifiersPerGroup = 2;  // format groupes
    public boolean registrationOpen = true;
    public long createdAt;
}
