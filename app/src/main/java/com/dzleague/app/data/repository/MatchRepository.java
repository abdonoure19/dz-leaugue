package com.dzleague.app.data.repository;

import androidx.lifecycle.LiveData;
import com.dzleague.app.AppContainer;
import com.dzleague.app.model.MatchDetails;
import com.dzleague.app.model.MatchEvent;
import com.dzleague.app.model.Sanction;
import java.util.List;

/** Version provisoire : lecture seule. Les actions arrivent à l'étape D. */
public class MatchRepository extends BaseRepository {

    public MatchRepository(AppContainer app) {
        super(app);
    }

    public LiveData<List<MatchDetails>> all() { return db.matches().observeAllDetails(); }
    public LiveData<List<MatchDetails>> between(long start, long end) { return db.matches().observeDetailsBetween(start, end); }
    public LiveData<List<MatchDetails>> byChampionship(long id) { return db.matches().observeDetailsByChampionship(id); }
    public LiveData<List<MatchDetails>> byTeam(long teamId) { return db.matches().observeDetailsByTeam(teamId); }
    public LiveData<MatchDetails> details(long id) { return db.matches().observeDetails(id); }
    public LiveData<Integer> liveCount() { return db.matches().observeLiveCount(); }
    public LiveData<Integer> matchCount() { return db.matches().observeCount(); }
    public LiveData<List<MatchEvent>> events(long matchId) { return db.events().observeByMatch(matchId); }
    public LiveData<List<MatchEvent>> validatedEvents(long championshipId) { return db.events().observeValidatedByChampionship(championshipId); }
    public LiveData<List<MatchEvent>> liveEvents() { return db.events().observeLive(); }
    public LiveData<List<MatchEvent>> allValidatedEvents() { return db.events().observeAllValidated(); }
    public LiveData<List<MatchEvent>> playerEvents(long playerId) { return db.events().observeValidatedByPlayer(playerId); }
    public LiveData<List<Sanction>> sanctions(long championshipId) { return db.sanctions().observeByChampionship(championshipId); }
    public LiveData<List<Sanction>> playerSanctions(long playerId) { return db.sanctions().observeByPlayer(playerId); }

    public void addSanction(Sanction s, Callback cb) {
        cb.onComplete("Disponible à l'étape D");
    }

    public void deleteSanction(long sanctionId, Callback cb) {
        cb.onComplete("Disponible à l'étape D");
    }
}
