package com.dzleague.app.data.repository;

import androidx.lifecycle.LiveData;

import com.dzleague.app.AppContainer;
import com.dzleague.app.model.AppNotification;
import com.dzleague.app.model.Match;
import com.dzleague.app.model.NotificationType;
import com.dzleague.app.notifications.NotificationHelper;

import java.util.List;

/**
 * Notifications LOCALES : générées sur l'appareil lors des changements effectués dans l'application.
 * Aucune notification n'est reçue d'un serveur (FCM non configuré, voir Documentation/NOTIFICATIONS.md).
 */
public class NotificationRepository extends BaseRepository {

    public NotificationRepository(AppContainer app) {
        super(app);
    }

    public LiveData<List<AppNotification>> all() {
        return db.notifications().observeAll();
    }

    public LiveData<Integer> unreadCount() {
        return db.notifications().observeUnreadCount();
    }

    public void markAllRead() {
        execute(Callback.NONE, () -> db.notifications().markAllRead());
    }

    public void clear() {
        execute(Callback.NONE, () -> db.notifications().deleteAll());
    }

    /** Thread disque. Publie une notification si le match concerne les favoris de l'appareil. */
    void publishForMatch(Match match, NotificationType type, String title, String body) {
        if (!app.favorites.concernsFavorites(match.id, match.championshipId, match.homeTeamId, match.awayTeamId)) {
            return;
        }
        publish(type, title, body, match.id);
    }

    /** Thread disque. */
    public void publish(NotificationType type, String title, String body, Long matchId) {
        AppNotification n = new AppNotification();
        n.type = type;
        n.title = title;
        n.body = body;
        n.matchId = matchId;
        n.createdAt = System.currentTimeMillis();
        n.id = db.notifications().insert(n);
        if (app.settings.notificationsEnabled()) {
            NotificationHelper.show(app.context, n);
        }
    }
}
