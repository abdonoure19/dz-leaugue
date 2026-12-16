package com.dzleague.app.ui.common;

import com.dzleague.app.model.MatchDetails;
import com.dzleague.app.ui.match.MatchFragment;

/** Version provisoire : carte simple. La carte complète arrive à l'étape D. */
public final class MatchItems {

    private MatchItems() {}

    public static FeedItem card(FeedFragment screen, MatchDetails d, FavoriteSet favorites, boolean showCompetition) {
        FeedItem item = FeedItem.match(d);
        item.subtitle = d.match.stage == null ? "" : d.match.stage;
        item.onClick = () -> screen.open(MatchFragment.newInstance(d.match.id));
        return item;
    }
}
