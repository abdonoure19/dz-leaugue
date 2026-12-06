package com.dzleague.app.domain;

import com.dzleague.app.model.TiebreakRule;

/** Barème et départage définis par le règlement du championnat. */
public final class PointsRules {
    public final int win, draw, loss;
    public final TiebreakRule tiebreak;

    public PointsRules(int win, int draw, int loss, TiebreakRule tiebreak) {
        this.win = win;
        this.draw = draw;
        this.loss = loss;
        this.tiebreak = tiebreak == null ? TiebreakRule.GOAL_DIFFERENCE_FIRST : tiebreak;
    }

    public static PointsRules standard() {
        return new PointsRules(3, 1, 0, TiebreakRule.GOAL_DIFFERENCE_FIRST);
    }
}
