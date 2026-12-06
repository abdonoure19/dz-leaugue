package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.dzleague.app.model.Match;
import com.dzleague.app.model.MatchDetails;

import java.util.List;

@Dao
public interface MatchDao {
    @Transaction
    @Query("SELECT * FROM matches ORDER BY kickoff")
    LiveData<List<MatchDetails>> observeAllDetails();

    @Transaction
    @Query("SELECT * FROM matches WHERE kickoff >= :start AND kickoff < :end ORDER BY kickoff")
    LiveData<List<MatchDetails>> observeDetailsBetween(long start, long end);

    @Transaction
    @Query("SELECT * FROM matches WHERE championshipId = :championshipId ORDER BY round, kickoff")
    LiveData<List<MatchDetails>> observeDetailsByChampionship(long championshipId);

    @Transaction
    @Query("SELECT * FROM matches WHERE homeTeamId = :teamId OR awayTeamId = :teamId ORDER BY kickoff")
    LiveData<List<MatchDetails>> observeDetailsByTeam(long teamId);

    @Transaction
    @Query("SELECT * FROM matches WHERE id = :id")
    LiveData<MatchDetails> observeDetails(long id);

    @Query("SELECT COUNT(*) FROM matches WHERE status = 'LIVE'")
    LiveData<Integer> observeLiveCount();

    @Query("SELECT COUNT(*) FROM matches")
    LiveData<Integer> observeCount();

    @Query("SELECT * FROM matches WHERE id = :id")
    Match get(long id);

    @Query("SELECT * FROM matches WHERE championshipId = :championshipId ORDER BY round, kickoff")
    List<Match> getByChampionship(long championshipId);

    @Query("SELECT * FROM matches WHERE status = 'SCHEDULED' AND kickoff > :now ORDER BY kickoff")
    List<Match> getUpcoming(long now);

    @Query("SELECT COUNT(*) FROM matches WHERE championshipId = :championshipId AND resultValidated = 1")
    int countValidated(long championshipId);

    @Insert
    long insert(Match match);

    @Insert
    void insertAll(List<Match> matches);

    @Update
    void update(Match match);

    @Delete
    void delete(Match match);

    @Query("DELETE FROM matches WHERE championshipId = :championshipId")
    void deleteByChampionship(long championshipId);
}
