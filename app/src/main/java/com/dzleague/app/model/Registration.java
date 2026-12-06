package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Inscription d'une équipe à un championnat (validée par l'organisateur). */
@Entity(tableName = "registrations",
        foreignKeys = {
                @ForeignKey(entity = Championship.class, parentColumns = "id",
                        childColumns = "championshipId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Team.class, parentColumns = "id",
                        childColumns = "teamId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index(value = {"championshipId", "teamId"}, unique = true), @Index("teamId")})
public class Registration {
    @PrimaryKey(autoGenerate = true) public long id;
    public long championshipId;
    public long teamId;
    public RegistrationStatus status = RegistrationStatus.PENDING;
    @Nullable public String groupName;
    public long createdAt;
}
