package com.dzleague.app.domain;

import com.dzleague.app.model.EventType;

/** Événement de match réduit aux informations utiles aux calculs. */
public final class EventInput {
    public final long matchId;
    public final EventType type;
    public final long teamId;     // équipe de l'auteur
    public final long playerId;   // 0 si inconnu

    public EventInput(long matchId, EventType type, long teamId, long playerId) {
        this.matchId = matchId;
        this.type = type;
        this.teamId = teamId;
        this.playerId = playerId;
    }
}
