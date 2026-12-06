package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dzleague.app.model.Championship;

import java.util.List;

@Dao
public interface ChampionshipDao {
    @Query("SELECT * FROM championships ORDER BY startDate DESC, name")
    LiveData<List<Championship>> observeAll();

    @Query("SELECT * FROM championships WHERE leagueId = :leagueId ORDER BY startDate DESC, name")
    LiveData<List<Championship>> observeByLeague(long leagueId);

    @Query("SELECT * FROM championships WHERE id = :id")
    LiveData<Championship> observe(long id);

    @Query("SELECT * FROM championships WHERE id = :id")
    Championship get(long id);

    @Query("SELECT c.* FROM championships c INNER JOIN registrations r ON r.championshipId = c.id "
            + "WHERE r.teamId = :teamId ORDER BY c.startDate DESC")
    LiveData<List<Championship>> observeByTeam(long teamId);

    @Query("SELECT * FROM championships WHERE name LIKE '%' || :q || '%' OR season LIKE '%' || :q || '%' "
            + "OR category LIKE '%' || :q || '%' ORDER BY name")
    LiveData<List<Championship>> search(String q);

    @Query("SELECT COUNT(*) FROM championships")
    LiveData<Integer> observeCount();

    @Insert
    long insert(Championship championship);

    @Update
    void update(Championship championship);

    @Delete
    void delete(Championship championship);
}
