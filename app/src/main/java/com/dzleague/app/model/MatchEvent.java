package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Événement d'un match : but, carton, remplacement. teamId = équipe de l'auteur. */
@Entity(tableName = "match_events",
        foreignKeys = @ForeignKey(entity = Match.class, parentColumns = "id",
                childColumns = "matchId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("matchId"), @Index("playerId")})
public class MatchEvent {
    @PrimaryKey(autoGenerate = true) public long id;
    public long matchId;
    public EventType type;
    public int minute;
    public long teamId;
    @Nullable public Long playerId;         // auteur (ou joueur sortant)
    @Nullable public Long relatedPlayerId;  // joueur entrant (remplacement)
    public long createdAt;
}
