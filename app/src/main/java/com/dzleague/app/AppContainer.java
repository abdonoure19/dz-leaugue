package com.dzleague.app;

import android.content.Context;

import com.dzleague.app.data.local.AppDatabase;
import com.dzleague.app.data.repository.CompetitionRepository;
import com.dzleague.app.data.repository.FavoriteRepository;
import com.dzleague.app.data.repository.MatchRepository;
import com.dzleague.app.data.repository.NotificationRepository;
import com.dzleague.app.data.repository.SessionManager;
import com.dzleague.app.data.repository.TeamRepository;
import com.dzleague.app.notifications.ReminderScheduler;

/** Conteneur de dépendances (injection manuelle, sans framework). */
public final class AppContainer {

    private static volatile AppContainer instance;

    public final Context context;
    public final AppDatabase db;
    public final AppExecutors executors = new AppExecutors();
    public final AppSettings settings;
    public final SessionManager session;
    public final NotificationRepository notifications;
    public final ReminderScheduler reminders;
    public final FavoriteRepository favorites;
    public final TeamRepository teams;
    public final CompetitionRepository competitions;
    public final MatchRepository matches;

    private AppContainer(Context context) {
        this.context = context.getApplicationContext();
        db = AppDatabase.create(this.context);
        settings = new AppSettings(this.context);
        session = new SessionManager(this);
        reminders = new ReminderScheduler(this);
        notifications = new NotificationRepository(this);
        favorites = new FavoriteRepository(this);
        teams = new TeamRepository(this);
        competitions = new CompetitionRepository(this);
        matches = new MatchRepository(this);
    }

    public static AppContainer get(Context context) {
        if (instance == null) {
            synchronized (AppContainer.class) {
                if (instance == null) instance = new AppContainer(context);
            }
        }
        return instance;
    }
}
