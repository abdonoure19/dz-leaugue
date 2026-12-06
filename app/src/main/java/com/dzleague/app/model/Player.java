package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "players",
        foreignKeys = @ForeignKey(entity = Team.class, parentColumns = "id",
                childColumns = "teamId", onDelete = ForeignKey.CASCADE),
        indices = @Index("teamId"))
public class Player {
    @PrimaryKey(autoGenerate = true) public long id;
    public long teamId;
    public String firstName;
    public String lastName;
    public int number;
    public Position position = Position.MIDFIELDER;
    public boolean captain;
    public int birthYear;
    @Nullable public String photoUri;

    public String fullName() {
        return (firstName == null ? "" : firstName + " ") + (lastName == null ? "" : lastName);
    }

    public String shortName() {
        String initial = firstName == null || firstName.isEmpty() ? "" : firstName.charAt(0) + ". ";
        return initial + (lastName == null ? "" : lastName);
    }
}
