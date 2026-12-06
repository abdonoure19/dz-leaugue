package com.dzleague.app.data.repository;

import androidx.lifecycle.LiveData;

import com.dzleague.app.AppContainer;
import com.dzleague.app.model.Favorite;
import com.dzleague.app.model.FavoriteType;

import java.util.List;

/** Favoris enregistrés sur l'appareil (accessibles aussi sans compte). */
public class FavoriteRepository extends BaseRepository {

    public FavoriteRepository(AppContainer app) {
        super(app);
    }

    public LiveData<List<Favorite>> all() {
        return db.favorites().observeAll();
    }

    public void toggle(FavoriteType type, long refId) {
        execute(Callback.NONE, () -> {
            if (db.favorites().count(type, refId) > 0) {
                db.favorites().delete(type, refId);
            } else {
                Favorite f = new Favorite();
                f.type = type;
                f.refId = refId;
                f.createdAt = System.currentTimeMillis();
                db.favorites().insert(f);
            }
            app.reminders.rescheduleAllSync();
        });
    }

    /** Thread disque : vrai si le match concerne un favori (match, équipe ou championnat). */
    public boolean concernsFavorites(long matchId, long championshipId, long homeId, long awayId) {
        for (Favorite f : db.favorites().getAll()) {
            switch (f.type) {
                case MATCH: if (f.refId == matchId) return true; break;
                case TEAM: if (f.refId == homeId || f.refId == awayId) return true; break;
                case CHAMPIONSHIP: if (f.refId == championshipId) return true; break;
                default: break;
            }
        }
        return false;
    }
}
