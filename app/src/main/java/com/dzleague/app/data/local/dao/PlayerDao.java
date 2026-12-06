package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dzleague.app.model.Player;

import java.util.List;

@Dao
public interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY lastName")
    LiveData<List<Player>> observeAll();

    @Query("SELECT * FROM players WHERE teamId = :teamId ORDER BY number")
    LiveData<List<Player>> observeByTeam(long teamId);

    @Query("SELECT * FROM players WHERE teamId = :teamId ORDER BY number")
    List<Player> getByTeam(long teamId);

    @Query("SELECT * FROM players WHERE id = :id")
    LiveData<Player> observe(long id);

    @Query("SELECT * FROM players WHERE id = :id")
    Player get(long id);

    @Query("SELECT * FROM players WHERE firstName LIKE '%' || :q || '%' OR lastName LIKE '%' || :q || '%' "
            + "ORDER BY lastName LIMIT 50")
    LiveData<List<Player>> search(String q);

    @Query("SELECT COUNT(*) FROM players WHERE teamId = :teamId AND number = :number AND id != :excludeId")
    int countNumber(long teamId, int number, long excludeId);

    @Query("UPDATE players SET captain = 0 WHERE teamId = :teamId")
    void clearCaptain(long teamId);

    @Query("SELECT COUNT(*) FROM players")
    LiveData<Integer> observeCount();

    @Insert
    long insert(Player player);

    @Update
    void update(Player player);

    @Delete
    void delete(Player player);
}
