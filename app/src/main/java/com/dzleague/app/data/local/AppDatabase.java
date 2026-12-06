package com.dzleague.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.dzleague.app.data.local.dao.ChampionshipDao;
import com.dzleague.app.data.local.dao.EventDao;
import com.dzleague.app.data.local.dao.FavoriteDao;
import com.dzleague.app.data.local.dao.LeagueDao;
import com.dzleague.app.data.local.dao.MatchDao;
import com.dzleague.app.data.local.dao.NotificationDao;
import com.dzleague.app.data.local.dao.PlayerDao;
import com.dzleague.app.data.local.dao.RegistrationDao;
import com.dzleague.app.data.local.dao.SanctionDao;
import com.dzleague.app.data.local.dao.TeamDao;
import com.dzleague.app.data.local.dao.UserDao;
import com.dzleague.app.model.AppNotification;
import com.dzleague.app.model.Championship;
import com.dzleague.app.model.Favorite;
import com.dzleague.app.model.League;
import com.dzleague.app.model.Match;
import com.dzleague.app.model.MatchEvent;
import com.dzleague.app.model.Player;
import com.dzleague.app.model.Registration;
import com.dzleague.app.model.Sanction;
import com.dzleague.app.model.Team;
import com.dzleague.app.model.User;

@Database(entities = {League.class, Championship.class, Team.class, Player.class, Registration.class,
        Match.class, MatchEvent.class, Favorite.class, Sanction.class, User.class, AppNotification.class},
        version = 1, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static final String NAME = "dzleague.db";

    public abstract LeagueDao leagues();
    public abstract ChampionshipDao championships();
    public abstract TeamDao teams();
    public abstract PlayerDao players();
    public abstract RegistrationDao registrations();
    public abstract MatchDao matches();
    public abstract EventDao events();
    public abstract FavoriteDao favorites();
    public abstract SanctionDao sanctions();
    public abstract UserDao users();
    public abstract NotificationDao notifications();

    public static AppDatabase create(Context context) {
        // Version 1 : pas encore de migration. Avant toute mise en production,
        // remplacer fallbackToDestructiveMigration par de vraies migrations.
        return Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, NAME)
                .fallbackToDestructiveMigration()
                .build();
    }
}
