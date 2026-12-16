package com.dzleague.app.data.repository;

import androidx.lifecycle.LiveData;
import com.dzleague.app.AppContainer;
import com.dzleague.app.model.Player;
import com.dzleague.app.model.Team;
import java.util.List;

/** Version provisoire : lecture seule. Les actions arrivent à l'étape C. */
public class TeamRepository extends BaseRepository {

    public TeamRepository(AppContainer app) {
        super(app);
    }

    public LiveData<List<Team>> teams() { return db.teams().observeAll(); }
    public LiveData<Team> team(long id) { return db.teams().observe(id); }
    public LiveData<List<Team>> searchTeams(String q) { return db.teams().search(q); }
    public LiveData<Integer> teamCount() { return db.teams().observeCount(); }
    public LiveData<List<Player>> players(long teamId) { return db.players().observeByTeam(teamId); }
    public LiveData<List<Player>> allPlayers() { return db.players().observeAll(); }
    public LiveData<Player> player(long id) { return db.players().observe(id); }
    public LiveData<List<Player>> searchPlayers(String q) { return db.players().search(q); }
    public LiveData<Integer> playerCount() { return db.players().observeCount(); }
}
