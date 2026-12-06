package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Rencontre d'un championnat. */
@Entity(tableName = "matches",
        foreignKeys = {
                @ForeignKey(entity = Championship.class, parentColumns = "id",
                        childColumns = "championshipId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Team.class, parentColumns = "id",
                        childColumns = "homeTeamId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Team.class, parentColumns = "id",
                        childColumns = "awayTeamId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index("championshipId"), @Index("homeTeamId"), @Index("awayTeamId"), @Index("kickoff")})
public class Match {
    @PrimaryKey(autoGenerate = true) public long id;
    public long championshipId;
    public int round;              // journée ou tour (1..n)
    public String stage;           // ex : "Journée 3", "Groupe A", "Demi-finales"
    @Nullable public String groupName;
    public boolean knockout;       // match à élimination (un vainqueur est requis)
    public long homeTeamId;
    public long awayTeamId;
    public long kickoff;           // epoch millis
    public String stadium;
    public MatchStatus status = MatchStatus.SCHEDULED;
    public int homeScore;
    public int awayScore;
    @Nullable public Long winnerTeamId;   // vainqueur aux tirs au but (élimination directe)
    public boolean resultValidated;
    public long startedAt;         // heure réelle du coup d'envoi (match en direct)
    @Nullable public String note;  // motif de report / annulation

    public boolean isPlayedOrLive() {
        return status == MatchStatus.LIVE || status == MatchStatus.FINISHED;
    }

    /** Vainqueur effectif : score, sinon tirs au but. 0 si nul / non décidé. */
    public long winnerId() {
        if (homeScore > awayScore) return homeTeamId;
        if (awayScore > homeScore) return awayTeamId;
        return winnerTeamId == null ? 0 : winnerTeamId;
    }
}
