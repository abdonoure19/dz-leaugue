package com.dzleague.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.dzleague.app.model.Role;

import org.junit.Test;

/** Règles d'autorisation par rôle et hachage des mots de passe (authentification locale). */
public class SecurityRulesTest {

    private static final RolePolicy.Actor ADMIN = new RolePolicy.Actor(1, Role.ADMIN, 0);
    private static final RolePolicy.Actor ORGA = new RolePolicy.Actor(2, Role.ORGANIZER, 0);
    private static final RolePolicy.Actor MANAGER = new RolePolicy.Actor(3, Role.TEAM_MANAGER, 10);
    private static final RolePolicy.Actor NEW_MANAGER = new RolePolicy.Actor(4, Role.TEAM_MANAGER, 0);
    private static final RolePolicy.Actor SUPPORTER = new RolePolicy.Actor(5, Role.SUPPORTER, 0);
    private static final RolePolicy.Actor GUEST = RolePolicy.Actor.guest();

    @Test
    public void onlyAdminManagesUsersAndCreatesLeagues() {
        assertTrue(RolePolicy.canManageUsers(ADMIN));
        assertTrue(RolePolicy.canCreateLeague(ADMIN));
        for (RolePolicy.Actor a : new RolePolicy.Actor[]{ORGA, MANAGER, SUPPORTER, GUEST}) {
            assertFalse(RolePolicy.canManageUsers(a));
            assertFalse(RolePolicy.canCreateLeague(a));
        }
    }

    @Test
    public void organizerManagesOnlyHisLeague() {
        assertTrue(RolePolicy.canManageLeague(ORGA, 2));
        assertFalse(RolePolicy.canManageLeague(ORGA, 99));
        assertFalse(RolePolicy.canManageLeague(ORGA, 0));   // ligue sans organisateur : admin seulement
        assertTrue(RolePolicy.canManageLeague(ADMIN, 0));
        assertFalse(RolePolicy.canManageLeague(MANAGER, 3));
        assertFalse(RolePolicy.canManageLeague(GUEST, 0));
    }

    @Test
    public void managerManagesOnlyHisTeam() {
        assertTrue(RolePolicy.canManageTeam(MANAGER, 10, 0));
        assertFalse(RolePolicy.canManageTeam(MANAGER, 11, 0));
        assertTrue(RolePolicy.canManageTeam(NEW_MANAGER, 12, 4));   // gestionnaire désigné sur l'équipe
        assertFalse(RolePolicy.canManageTeam(SUPPORTER, 10, 0));
        assertFalse(RolePolicy.canManageTeam(GUEST, 10, 0));
        assertTrue(RolePolicy.canRegisterTeam(MANAGER, 10, 0));
        assertFalse(RolePolicy.canRegisterTeam(MANAGER, 11, 0));
    }

    @Test
    public void managerCreatesOnlyOneTeam() {
        assertTrue(RolePolicy.canCreateTeam(NEW_MANAGER));
        assertFalse(RolePolicy.canCreateTeam(MANAGER));
        assertFalse(RolePolicy.canCreateTeam(SUPPORTER));
        assertFalse(RolePolicy.canCreateTeam(GUEST));
    }

    @Test
    public void passwordHashIsSaltedAndVerifiable() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("Secret123", salt);
        assertNotEquals("Secret123", hash);
        assertTrue(PasswordHasher.verify("Secret123", salt, hash));
        assertFalse(PasswordHasher.verify("secret123", salt, hash));
        String otherSalt = PasswordHasher.newSalt();
        assertNotEquals(salt, otherSalt);
        assertNotEquals(hash, PasswordHasher.hash("Secret123", otherSalt));
        assertEquals(hash, PasswordHasher.hash("Secret123", salt));
    }

    @Test
    public void passwordStrength() {
        assertTrue(PasswordHasher.isStrongEnough("abcdefg1"));
        assertFalse(PasswordHasher.isStrongEnough("abc1"));
        assertFalse(PasswordHasher.isStrongEnough("abcdefgh"));
        assertFalse(PasswordHasher.isStrongEnough("12345678"));
        assertFalse(PasswordHasher.isStrongEnough(null));
    }
}
