package com.dzleague.app.data.demo;

import com.dzleague.app.AppContainer;
import com.dzleague.app.R;
import com.dzleague.app.data.repository.Callback;
import com.dzleague.app.domain.RolePolicy;
import com.dzleague.app.model.User;

/** Gestion du jeu de démonstration (réservée à l'administrateur). */
public final class DataMaintenance {

    private DataMaintenance() {}

    /** Efface tout puis recharge le jeu de démonstration (la session est fermée). */
    public static void reloadDemo(AppContainer app, Callback cb) {
        run(app, cb, () -> {
            app.db.clearAllTables();
            app.settings.setDemoDataLoaded(false);
            new DemoDataSeeder(app).seed();
            app.session.switchToSync(null);
        });
    }

    /** Efface toutes les données (démo comprise) en conservant le compte administrateur courant. */
    public static void startEmpty(AppContainer app, Callback cb) {
        run(app, cb, () -> {
            User me = app.db.users().get(app.session.user().id);
            app.db.clearAllTables();
            me.id = 0;
            me.teamId = null;
            me.id = app.db.users().insert(me);
            app.settings.setDemoDataLoaded(false);
            app.session.switchToSync(me);
            app.reminders.rescheduleAllSync();
        });
    }

    private static void run(AppContainer app, Callback cb, Runnable op) {
        if (!RolePolicy.isAdmin(app.session.actor())) {
            cb.onComplete(app.context.getString(R.string.err_forbidden));
            return;
        }
        app.executors.io(() -> {
            String error = null;
            try {
                op.run();
            } catch (Exception e) {
                error = app.context.getString(R.string.err_unexpected, e.getClass().getSimpleName());
            }
            final String result = error;
            app.executors.main(() -> cb.onComplete(result));
        });
    }
}
