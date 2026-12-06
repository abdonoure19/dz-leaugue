package com.dzleague.app.model;

public enum EventType {
    GOAL,
    OWN_GOAL,
    PENALTY_GOAL,
    YELLOW_CARD,
    RED_CARD,
    SUBSTITUTION;

    public boolean isGoal() {
        return this == GOAL || this == OWN_GOAL || this == PENALTY_GOAL;
    }
}
