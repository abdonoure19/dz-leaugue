package com.dzleague.app.ui.favorites;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.dzleague.app.MainActivity;
import com.dzleague.app.R;
import com.dzleague.app.model.Championship;
import com.dzleague.app.model.Favorite;
import com.dzleague.app.model.FavoriteType;
import com.dzleague.app.model.League;
import com.dzleague.app.model.MatchDetails;
import com.dzleague.app.model.MatchStatus;
import com.dzleague.app.model.Team;
import com.dzleague.app.ui.championship.ChampionshipFragment;
import com.dzleague.app.ui.common.FavoriteSet;
import com.dzleague.app.ui.common.FeedFragment;
import com.dzleague.app.ui.common.FeedItem;
import com.dzleague.app.ui.common.MatchItems;
import com.dzleague.app.ui.leagues.LeagueFragment;
import com.dzleague.app.ui.team.TeamFragment;

import java.util.ArrayList;
import java.util.List;

/** Favoris de l'appareil : équipes, ligues, championnats, matchs + prochains matchs suivis. */
public class FavoritesFragment extends FeedFragment {

    private LiveData<List<Favorite>> favorites;
    private LiveData<List<Team>> teams;
    private LiveData<List<League>> leagues;
    private LiveData<List<Championship>> championships;
    private LiveData<List<MatchDetails>> matches;

    @Override
    protected boolean isRoot() {
        return true;
    }

    @Override
    protected void onReady(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setTitle(R.string.nav_favorites);
        setSubtitle(getString(R.string.favorites_subtitle));
        favorites = app.favorites.all();
        teams = app.teams.teams();
        leagues = app.competitions.leagues();
        championships = app.competitions.championships();
        matches = app.matches.all();
        observe(favorites);
        observe(teams);
        observe(leagues);
        observe(championships);
        observe(matches);
    }

    @Override
    protected List<FeedItem> build() {
        List<FeedItem> items = new ArrayList<>();
        FavoriteSet fav = new FavoriteSet(favorites.getValue());
        if (fav.size() == 0) {
            FeedItem empty = emptyItem(R.drawable.ic_star_border, R.string.favorites_empty, R.string.favorites_empty_hint);
            empty.actionLabel = getString(R.string.browse_leagues);
            empty.onAction = () -> ((MainActivity) requireActivity()).selectTab(MainActivity.TAB_LEAGUES);
            items.add(empty);
            return items;
        }
        if (!app.settings.notificationsEnabled()) items.add(FeedItem.banner(getString(R.string.notifications_disabled_note)));

        List<MatchDetails> upcoming = new ArrayList<>();
        List<MatchDetails> favMatches = new ArrayList<>();
        if (matches.getValue() != null) {
            for (MatchDetails d : matches.getValue()) {
                boolean concerned = fav.concernsMatch(d.match.id, d.match.championshipId, d.match.homeTeamId, d.match.awayTeamId);
                if (concerned && (d.match.status == MatchStatus.SCHEDULED || d.match.status == MatchStatus.LIVE)) upcoming.add(d);
                if (fav.has(FavoriteType.MATCH, d.match.id)) favMatches.add(d);
            }
        }
        if (!upcoming.isEmpty()) {
            items.add(section(R.string.next_matches));
            for (int i = 0; i < Math.min(5, upcoming.size()); i++) items.add(MatchItems.card(this, upcoming.get(i), fav, true));
        }

        List<FeedItem> teamRows = new ArrayList<>();
        if (teams.getValue() != null) {
            for (Team t : teams.getValue()) {
                if (!fav.has(FavoriteType.TEAM, t.id)) continue;
                FeedItem row = FeedItem.row(t.name, t.commune);
                row.team = t;
                row.imageUri = t.logoUri;
                row.showStar = true;
                row.starred = true;
                row.onStar = () -> app.favorites.toggle(FavoriteType.TEAM, t.id);
                row.onClick = () -> open(TeamFragment.newInstance(t.id));
                teamRows.add(row);
            }
        }
        if (!teamRows.isEmpty()) {
            items.add(section(R.string.tab_teams));
            items.addAll(teamRows);
        }

        List<FeedItem> compRows = new ArrayList<>();
        if (leagues.getValue() != null) {
            for (League l : leagues.getValue()) {
                if (!fav.has(FavoriteType.LEAGUE, l.id)) continue;
                FeedItem row = FeedItem.row(l.name, l.wilaya);
                row.icon = R.drawable.ic_trophy;
                row.showStar = true;
                row.starred = true;
                row.onStar = () -> app.favorites.toggle(FavoriteType.LEAGUE, l.id);
                row.onClick = () -> open(LeagueFragment.newInstance(l.id));
                compRows.add(row);
            }
        }
        if (championships.getValue() != null) {
            for (Championship c : championships.getValue()) {
                if (!fav.has(FavoriteType.CHAMPIONSHIP, c.id)) continue;
                FeedItem row = FeedItem.row(c.name, c.season + " • " + c.category);
                row.icon = R.drawable.ic_trophy;
                row.accent = R.color.secondary;
                row.showStar = true;
                row.starred = true;
                row.onStar = () -> app.favorites.toggle(FavoriteType.CHAMPIONSHIP, c.id);
                row.onClick = () -> open(ChampionshipFragment.newInstance(c.id));
                compRows.add(row);
            }
        }
        if (!compRows.isEmpty()) {
            items.add(section(R.string.competitions));
            items.addAll(compRows);
        }
        if (!favMatches.isEmpty()) {
            items.add(section(R.string.favorite_matches));
            for (MatchDetails d : favMatches) items.add(MatchItems.card(this, d, fav, true));
        }
        return items;
    }
}
