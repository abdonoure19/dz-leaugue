package com.dzleague.app.ui.common;

import com.dzleague.app.model.Favorite;
import com.dzleague.app.model.FavoriteType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Instantané des favoris pour des tests rapides lors de la construction des listes. */
public final class FavoriteSet {
    private final Set<String> keys = new HashSet<>();

    public FavoriteSet(List<Favorite> favorites) {
        if (favorites != null) for (Favorite f : favorites) keys.add(f.type + ":" + f.refId);
    }

    public boolean has(FavoriteType type, long id) {
        return keys.contains(type + ":" + id);
    }

    public boolean concernsMatch(long matchId, long championshipId, long homeId, long awayId) {
        return has(FavoriteType.MATCH, matchId) || has(FavoriteType.TEAM, homeId) || has(FavoriteType.TEAM, awayId)
                || has(FavoriteType.CHAMPIONSHIP, championshipId);
    }

    public int size() {
        return keys.size();
    }
}
