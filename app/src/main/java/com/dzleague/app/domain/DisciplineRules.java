package com.dzleague.app.domain;


import java.util.ArrayList;
import java.util.List;

/** Version provisoire : aucune suspension automatique. Les règles arrivent à l'étape E. */
public final class DisciplineRules {

    public static final int YELLOW_THRESHOLD = 3;

    private DisciplineRules() {}

    public static final class Decision {
        public final long playerId;
        public final long teamId;
        public final int matches;
        public final String reason;

        Decision(long playerId, long teamId, int matches, String reason) {
            this.playerId = playerId;
            this.teamId = teamId;
            this.matches = matches;
            this.reason = reason;
        }
    }

    public static List<Decision> evaluate(List<EventInput> matchEvents, List<EventInput> previousEvents) {
        return new ArrayList<>();
    }
}
