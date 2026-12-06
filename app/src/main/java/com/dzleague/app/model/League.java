package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Ligue (instance organisatrice), ex : Ligue de wilaya de Tlemcen. */
@Entity(tableName = "leagues")
public class League {
    @PrimaryKey(autoGenerate = true) public long id;
    public String name;
    public String wilaya;
    public String description;
    @Nullable public Long organizerId;
    public long createdAt;
}
