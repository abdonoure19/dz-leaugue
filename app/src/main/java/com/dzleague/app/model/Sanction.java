package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "sanctions",
        foreignKeys = {
                @ForeignKey(entity = Championship.class, parentColumns = "id",
                        childColumns = "championshipId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Player.class, parentColumns = "id",
                        childColumns = "playerId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index("championshipId"), @Index("playerId")})
public class Sanction {
    @PrimaryKey(autoGenerate = true) public long id;
    public long championshipId;
    public long playerId;
    public long teamId;
    public SanctionType type = SanctionType.SUSPENSION;
    public int matches;            // nombre de matchs de suspension
    public String reason;
    public boolean automatic;      // générée par les règles disciplinaires
    @Nullable public Long sourceMatchId;
    public long createdAt;
}
