package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.dzleague.app.model.Favorite;
import com.dzleague.app.model.FavoriteType;

import java.util.List;

@Dao
public interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    LiveData<List<Favorite>> observeAll();

    @Query("SELECT * FROM favorites")
    List<Favorite> getAll();

    @Query("SELECT COUNT(*) FROM favorites WHERE type = :type AND refId = :refId")
    int count(FavoriteType type, long refId);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Favorite favorite);

    @Query("DELETE FROM favorites WHERE type = :type AND refId = :refId")
    void delete(FavoriteType type, long refId);
}
