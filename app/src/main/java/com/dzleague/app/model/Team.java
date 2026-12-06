package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Équipe associée à une commune. */
@Entity(tableName = "teams")
public class Team {
    @PrimaryKey(autoGenerate = true) public long id;
    public String name;
    public String shortName;   // initiales affichées dans l'écusson
    public String commune;
    public String wilaya;
    public String stadium;
    public int foundedYear;
    public int color;          // couleur ARGB de l'écusson
    @Nullable public String logoUri;
    @Nullable public Long managerUserId;
    public long createdAt;
}
