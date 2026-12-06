package com.dzleague.app.domain;

import com.dzleague.app.model.Role;

/**
 * Règles d'autorisation côté application. Elles devront être reproduites côté serveur
 * (permissions DRF) : la vérification client ne suffit jamais à elle seule.
 */
public final class RolePolicy {

    private RolePolicy() {}

    /** Utilisateur courant réduit aux informations d'autorisation. role == null : visiteur. */
    public static final class Actor {
        public final long userId;
        public final Role role;
        public final long managedTeamId;

        public Actor(long userId, Role role, long managedTeamId) {
            this.userId = userId;
            this.role = role;
            this.managedTeamId = managedTeamId;
        }

        public static Actor guest() {
            return new Actor(0, null, 0);
        }

        public boolean isAuthenticated() {
            return role != null;
        }
    }

    public static boolean isAdmin(Actor a) {
        return a != null && a.role == Role.ADMIN;
    }

    public static boolean canManageUsers(Actor a) {
        return isAdmin(a);
    }

    public static boolean canCreateLeague(Actor a) {
        return isAdmin(a);
    }

    /** Gérer une ligue et ses championnats : admin, ou organisateur désigné de la ligue. */
    public static boolean canManageLeague(Actor a, long leagueOrganizerId) {
        if (isAdmin(a)) return true;
        return a != null && a.role == Role.ORGANIZER && leagueOrganizerId != 0 && leagueOrganizerId == a.userId;
    }

    /** Créer une équipe : responsable sans équipe, organisateur ou admin. */
    public static boolean canCreateTeam(Actor a) {
        if (a == null || a.role == null) return false;
        switch (a.role) {
            case ADMIN:
            case ORGANIZER:
                return true;
            case TEAM_MANAGER:
                return a.managedTeamId == 0;
            default:
                return false;
        }
    }

    /** Modifier une équipe et son effectif : admin, organisateur, ou responsable de CETTE équipe. */
    public static boolean canManageTeam(Actor a, long teamId, long teamManagerUserId) {
        if (a == null || a.role == null) return false;
        if (a.role == Role.ADMIN || a.role == Role.ORGANIZER) return true;
        return a.role == Role.TEAM_MANAGER
                && (a.managedTeamId == teamId || (teamManagerUserId != 0 && teamManagerUserId == a.userId));
    }

    /** Inscrire une équipe à un championnat : son responsable (ou admin / organisateur). */
    public static boolean canRegisterTeam(Actor a, long teamId, long teamManagerUserId) {
        return canManageTeam(a, teamId, teamManagerUserId);
    }

    public static boolean canUseFavorites(Actor a) {
        return true; // favoris stockés sur l'appareil, accessibles aussi aux visiteurs
    }
}
