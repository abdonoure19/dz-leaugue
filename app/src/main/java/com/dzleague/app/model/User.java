package com.dzleague.app.model;

import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Compte utilisateur LOCAL (démonstration). Le mot de passe est haché (PBKDF2 + sel),
 * mais l'authentification n'est pas sécurisée côté serveur tant qu'aucun backend n'existe.
 */
@Entity(tableName = "users", indices = @Index(value = "username", unique = true))
public class User {
    @PrimaryKey(autoGenerate = true) public long id;
    public String username;
    public String displayName;
    public Role role = Role.SUPPORTER;
    public String passwordHash;
    public String salt;
    @Nullable public Long teamId;     // équipe gérée (responsable d'équipe)
    public long createdAt;
}
