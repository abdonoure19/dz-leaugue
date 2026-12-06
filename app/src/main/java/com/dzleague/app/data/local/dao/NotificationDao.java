package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.dzleague.app.model.AppNotification;

import java.util.List;

@Dao
public interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC LIMIT 200")
    LiveData<List<AppNotification>> observeAll();

    @Query("SELECT COUNT(*) FROM notifications WHERE read = 0")
    LiveData<Integer> observeUnreadCount();

    @Insert
    long insert(AppNotification notification);

    @Query("UPDATE notifications SET read = 1")
    void markAllRead();

    @Query("DELETE FROM notifications")
    void deleteAll();
}
