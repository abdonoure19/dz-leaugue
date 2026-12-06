package com.dzleague.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Préférences locales de l'utilisateur. */
public final class AppSettings {
    private static final String FILE = "settings";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_REMINDER_MINUTES = "reminder_minutes";
    private static final String KEY_DEMO_LOADED = "demo_loaded";

    private final SharedPreferences prefs;

    public AppSettings(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean notificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public int reminderMinutes() {
        return prefs.getInt(KEY_REMINDER_MINUTES, 60);
    }

    public void setReminderMinutes(int minutes) {
        prefs.edit().putInt(KEY_REMINDER_MINUTES, minutes).apply();
    }

    /** true si la base contient le jeu de données de démonstration. */
    public boolean demoDataLoaded() {
        return prefs.getBoolean(KEY_DEMO_LOADED, false);
    }

    public void setDemoDataLoaded(boolean loaded) {
        prefs.edit().putBoolean(KEY_DEMO_LOADED, loaded).apply();
    }
}
