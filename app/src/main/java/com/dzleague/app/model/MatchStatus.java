package com.dzleague.app.model;

/** Statuts officiels d'une rencontre (conception, module C). */
public enum MatchStatus {
    SCHEDULED,  // à venir
    LIVE,       // en direct
    FINISHED,   // terminé
    POSTPONED,  // reporté
    CANCELLED   // annulé
}
