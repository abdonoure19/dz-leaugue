package com.dzleague.app.data.repository;

import androidx.lifecycle.LiveData;
import com.dzleague.app.AppContainer;
import com.dzleague.app.model.Championship;
import com.dzleague.app.model.League;
import com.dzleague.app.model.Registration;
import java.util.List;

/** Version provisoire : lecture seule. Les actions arrivent à l'étape B. */
public class CompetitionRepository extends BaseRepository {

    public CompetitionRepository(AppContainer app) {
        super(app);
    }

    public LiveData<List<League>> leagues() { return db.leagues().observeAll(); }
    public LiveData<League> league(long id) { return db.leagues().observe(id); }
    public LiveData<List<League>> searchLeagues(String q) { return db.leagues().search(q); }
    public LiveData<List<Championship>> championships() { return db.championships().observeAll(); }
    public LiveData<List<Championship>> championshipsByLeague(long leagueId) { return db.championships().observeByLeague(leagueId); }
    public LiveData<List<Championship>> championshipsByTeam(long teamId) { return db.championships().observeByTeam(teamId); }
    public LiveData<Championship> championship(long id) { return db.championships().observe(id); }
    public LiveData<List<Championship>> searchChampionships(String q) { return db.championships().search(q); }
    public LiveData<Integer> championshipCount() { return db.championships().observeCount(); }
    public LiveData<List<Registration>> registrations(long championshipId) { return db.registrations().observeByChampionship(championshipId); }
    public LiveData<List<Registration>> registrationsByTeam(long teamId) { return db.registrations().observeByTeam(teamId); }
    public LiveData<List<Registration>> pendingRegistrations() { return db.registrations().observePending(); }
}
