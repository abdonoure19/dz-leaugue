package com.dzleague.app.data.repository;

import androidx.annotation.StringRes;

import com.dzleague.app.AppContainer;
import com.dzleague.app.R;
import com.dzleague.app.data.local.AppDatabase;
import com.dzleague.app.domain.RolePolicy;
import com.dzleague.app.model.Championship;
import com.dzleague.app.model.League;

abstract class BaseRepository {

    /** Erreur métier remontée à l'interface. */
    static final class OpException extends RuntimeException {
        OpException(String message) {
            super(message);
        }
    }

    interface Op {
        void run();
    }

    final AppContainer app;
    final AppDatabase db;

    BaseRepository(AppContainer app) {
        this.app = app;
        this.db = app.db;
    }

    String str(@StringRes int res, Object... args) {
        return app.context.getString(res, args);
    }

    OpException fail(@StringRes int res, Object... args) {
        return new OpException(str(res, args));
    }

    RolePolicy.Actor actor() {
        return app.session.actor();
    }

    /** Exécute une opération sur le thread disque et renvoie le résultat sur le thread principal. */
    void execute(Callback callback, Op op) {
        app.executors.io(() -> {
            String error = null;
            try {
                op.run();
            } catch (OpException e) {
                error = e.getMessage();
            } catch (Exception e) {
                error = str(R.string.err_unexpected, e.getClass().getSimpleName());
            }
            final String result = error;
            app.executors.main(() -> (callback == null ? Callback.NONE : callback).onComplete(result));
        });
    }

    /** Vérifie (thread disque) que l'acteur courant gère la ligue du championnat. */
    void requireChampionshipManager(long championshipId) {
        Championship c = db.championships().get(championshipId);
        if (c == null) throw fail(R.string.err_not_found);
        requireLeagueManager(c.leagueId);
    }

    void requireLeagueManager(long leagueId) {
        League league = db.leagues().get(leagueId);
        if (league == null) throw fail(R.string.err_not_found);
        long organizer = league.organizerId == null ? 0 : league.organizerId;
        if (!RolePolicy.canManageLeague(actor(), organizer)) throw fail(R.string.err_forbidden);
    }
}
