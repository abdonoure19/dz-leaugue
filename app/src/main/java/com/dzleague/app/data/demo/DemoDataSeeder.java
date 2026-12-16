package com.dzleague.app.data.demo;

import com.dzleague.app.AppContainer;
import com.dzleague.app.data.local.AppDatabase;
import com.dzleague.app.domain.PasswordHasher;
import com.dzleague.app.model.Role;
import com.dzleague.app.model.User;

/**
 * Version provisoire : comptes de démonstration.
 * Les ligues locales fictives arrivent à l'étape E.
 */
public final class DemoDataSeeder {

    private final AppContainer app;
    private final AppDatabase db;
    private final long now = System.currentTimeMillis();

    public DemoDataSeeder(AppContainer app) {
        this.app = app;
        this.db = app.db;
    }

    public void seed() {
        db.runInTransaction(() -> {
            account("admin", "Administrateur DzLeague", Role.ADMIN, "Admin2026!");
            account("orga.tlemcen", "Organisateur Tlemcen", Role.ORGANIZER, "Orga2026!");
            account("orga.oran", "Organisateur Oran", Role.ORGANIZER, "Orga2026!");
            account("orga.ligue1", "Organisateur Ligue 1", Role.ORGANIZER, "Orga2026!");
            account("resp.mca", "Responsable MC Alger", Role.TEAM_MANAGER, "Resp2026!");
            account("resp.irbm", "Responsable IRB Maghnia", Role.TEAM_MANAGER, "Resp2026!");
            account("supporter", "Supporter", Role.SUPPORTER, "Supp2026!");
        });
        app.settings.setDemoDataLoaded(true);
        app.settings.setRealSeasonLoaded(false);
    }

    /** La saison réelle arrive à l'étape C. */
    public void upgrade() {
    }

    private User account(String username, String name, Role role, String password) {
        User existing = db.users().findByUsername(username);
        return existing != null ? existing : user(username, name, role, password, null);
    }

    private User user(String username, String name, Role role, String password, Long teamId) {
        User u = new User();
        u.username = username;
        u.displayName = name;
        u.role = role;
        u.salt = PasswordHasher.newSalt();
        u.passwordHash = PasswordHasher.hash(password, u.salt);
        u.teamId = teamId;
        u.createdAt = now;
        u.id = db.users().insert(u);
        return u;
    }
}
