package com.dzleague.app;

import android.app.Application;

import com.dzleague.app.data.demo.DemoDataSeeder;
import com.dzleague.app.notifications.NotificationHelper;

public class DzLeagueApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppContainer container = AppContainer.get(this);
        NotificationHelper.createChannels(this);
        container.executors.io(() -> {
            prepareData(container);
            container.session.restore();
            container.reminders.rescheduleAllSync();
        });
    }

    /** Thread disque. Prépare les données au démarrage de l'application. */
    static void prepareData(AppContainer container) {
        // Premier lancement : base vide -> jeu de démonstration (clairement signalé dans l'UI)
        if (container.db.users().count() == 0) {
            new DemoDataSeeder(container).seed();
        } else if (container.settings.demoDataLoaded() && !container.settings.realSeasonLoaded()) {
            new DemoDataSeeder(container).upgrade();
        }
    }
}
