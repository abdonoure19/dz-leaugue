package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Notification affichée dans le centre de notifications de l'application. */
@Entity(tableName = "notifications")
public class AppNotification {
    @PrimaryKey(autoGenerate = true) public long id;
    public NotificationType type;
    public String title;
    public String body;
    @Nullable public Long matchId;
    public boolean read;
    public long createdAt;
}
