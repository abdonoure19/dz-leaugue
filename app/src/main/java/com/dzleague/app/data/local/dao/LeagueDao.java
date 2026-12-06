package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dzleague.app.model.League;

import java.util.List;

@Dao
public interface LeagueDao {
    @Query("SELECT * FROM leagues ORDER BY name")
    LiveData<List<League>> observeAll();

    @Query("SELECT * FROM leagues WHERE id = :id")
    LiveData<League> observe(long id);

    @Query("SELECT * FROM leagues WHERE id = :id")
    League get(long id);

    @Query("SELECT * FROM leagues ORDER BY name")
    List<League> getAll();

    @Query("SELECT * FROM leagues WHERE name LIKE '%' || :q || '%' OR wilaya LIKE '%' || :q || '%' ORDER BY name")
    LiveData<List<League>> search(String q);

    @Query("SELECT COUNT(*) FROM leagues")
    int count();

    @Insert
    long insert(League league);

    @Update
    void update(League league);

    @Delete
    void delete(League league);
}
