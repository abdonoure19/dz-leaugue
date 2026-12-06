package com.dzleague.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.dzleague.app.model.MatchEvent;

import java.util.List;

@Dao
public interface EventDao {
    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY minute, createdAt")
    LiveData<List<MatchEvent>> observeByMatch(long matchId);

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY minute, createdAt")
    List<MatchEvent> getByMatch(long matchId);

    /** Événements des matchs au résultat validé d'un championnat (base des statistiques). */
    @Query("SELECT e.* FROM match_events e INNER JOIN matches m ON m.id = e.matchId "
            + "WHERE m.championshipId = :championshipId AND m.resultValidated = 1 ORDER BY m.kickoff, e.minute")
    LiveData<List<MatchEvent>> observeValidatedByChampionship(long championshipId);

    @Query("SELECT e.* FROM match_events e INNER JOIN matches m ON m.id = e.matchId "
            + "WHERE m.championshipId = :championshipId AND m.resultValidated = 1 AND m.id != :excludeMatchId")
    List<MatchEvent> getValidatedByChampionship(long championshipId, long excludeMatchId);

    @Query("SELECT e.* FROM match_events e INNER JOIN matches m ON m.id = e.matchId "
            + "WHERE (e.playerId = :playerId OR e.relatedPlayerId = :playerId) AND m.resultValidated = 1 "
            + "ORDER BY m.kickoff DESC")
    LiveData<List<MatchEvent>> observeValidatedByPlayer(long playerId);

    @Query("SELECT e.* FROM match_events e INNER JOIN matches m ON m.id = e.matchId WHERE m.resultValidated = 1")
    LiveData<List<MatchEvent>> observeAllValidated();

    /** Événements des matchs en cours ou terminés non encore validés (direct). */
    @Query("SELECT e.* FROM match_events e INNER JOIN matches m ON m.id = e.matchId "
            + "WHERE m.status = 'LIVE' OR (m.status = 'FINISHED' AND m.resultValidated = 0) ORDER BY e.minute")
    LiveData<List<MatchEvent>> observeLive();

    @Query("SELECT * FROM match_events WHERE id = :id")
    MatchEvent get(long id);

    @Insert
    long insert(MatchEvent event);

    @Insert
    void insertAll(List<MatchEvent> events);

    @Delete
    void delete(MatchEvent event);
}
