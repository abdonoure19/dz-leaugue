package com.dzleague.app.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Favori stocké sur l'appareil. */
@Entity(tableName = "favorites", indices = @Index(value = {"type", "refId"}, unique = true))
public class Favorite {
    @PrimaryKey(autoGenerate = true) public long id;
    public FavoriteType type;
    public long refId;
    public long createdAt;
}
