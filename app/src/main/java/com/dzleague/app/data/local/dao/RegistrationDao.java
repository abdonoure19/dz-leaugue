package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.dzleague.app.model.Registration;

import java.util.List;

@Dao
public interface RegistrationDao {
    @Query("SELECT * FROM registrations WHERE championshipId = :championshipId ORDER BY createdAt")
    LiveData<List<Registration>> observeByChampionship(long championshipId);

    @Query("SELECT * FROM registrations WHERE teamId = :teamId ORDER BY createdAt DESC")
    LiveData<List<Registration>> observeByTeam(long teamId);

    @Query("SELECT * FROM registrations WHERE status = 'PENDING' ORDER BY createdAt")
    LiveData<List<Registration>> observePending();

    @Query("SELECT * FROM registrations WHERE championshipId = :championshipId ORDER BY createdAt")
    List<Registration> getByChampionship(long championshipId);

    @Query("SELECT * FROM registrations WHERE id = :id")
    Registration get(long id);

    @Query("SELECT * FROM registrations WHERE championshipId = :championshipId AND teamId = :teamId")
    Registration find(long championshipId, long teamId);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Registration registration);

    @Update
    void update(Registration registration);

    @Update
    void updateAll(List<Registration> registrations);

    @Delete
    void delete(Registration registration);
}
