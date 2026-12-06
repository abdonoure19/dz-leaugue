package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.dzleague.app.model.Sanction;

import java.util.List;

@Dao
public interface SanctionDao {
    @Query("SELECT * FROM sanctions WHERE championshipId = :championshipId ORDER BY createdAt DESC")
    LiveData<List<Sanction>> observeByChampionship(long championshipId);

    @Query("SELECT * FROM sanctions WHERE playerId = :playerId ORDER BY createdAt DESC")
    LiveData<List<Sanction>> observeByPlayer(long playerId);

    @Query("SELECT * FROM sanctions WHERE id = :id")
    Sanction get(long id);

    @Query("DELETE FROM sanctions WHERE sourceMatchId = :matchId AND automatic = 1")
    void deleteAutomaticForMatch(long matchId);

    @Insert
    long insert(Sanction sanction);

    @Delete
    void delete(Sanction sanction);
}
