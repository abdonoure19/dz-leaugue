package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.dzleague.app.model.Team;

import java.util.List;

@Dao
public interface TeamDao {
    @Query("SELECT * FROM teams ORDER BY name")
    LiveData<List<Team>> observeAll();

    @Query("SELECT * FROM teams WHERE id = :id")
    LiveData<Team> observe(long id);

    @Query("SELECT * FROM teams WHERE id = :id")
    Team get(long id);

    @Query("SELECT * FROM teams ORDER BY name")
    List<Team> getAll();

    @Query("SELECT t.* FROM teams t INNER JOIN registrations r ON r.teamId = t.id "
            + "WHERE r.championshipId = :championshipId AND r.status = 'APPROVED' ORDER BY r.createdAt, t.id")
    List<Team> getApproved(long championshipId);

    @Query("SELECT * FROM teams WHERE name LIKE '%' || :q || '%' OR commune LIKE '%' || :q || '%' "
            + "OR wilaya LIKE '%' || :q || '%' ORDER BY name")
    LiveData<List<Team>> search(String q);

    @Query("SELECT COUNT(*) FROM teams")
    LiveData<Integer> observeCount();

    @Insert
    long insert(Team team);

    @Update
    void update(Team team);

    @Delete
    void delete(Team team);
}
