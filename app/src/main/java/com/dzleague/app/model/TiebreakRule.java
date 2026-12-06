package com.dzleague.app.model;

/** Ordre des critères de départage après les points (défini dans le règlement du championnat). */
public enum TiebreakRule {
    GOAL_DIFFERENCE_FIRST,  // différence de buts générale, buts marqués, puis confrontations directes
    HEAD_TO_HEAD_FIRST      // confrontations directes, puis différence de buts générale, buts marqués
}
