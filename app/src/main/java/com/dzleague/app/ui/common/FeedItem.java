package com.dzleague.app.ui.common;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;

import com.dzleague.app.domain.StandingRow;
import com.dzleague.app.model.MatchDetails;
import com.dzleague.app.model.MatchEvent;
import com.dzleague.app.model.Team;

import java.util.ArrayList;
import java.util.List;

/**
 * Élément générique d'une liste d'écran. Tous les écrans de l'application sont construits
 * à partir de ces briques réutilisables (affichées par {@link FeedAdapter}).
 */
public class FeedItem {
    public static final int DATES = 0;
    public static final int CHIPS = 1;
    public static final int SECTION = 2;
    public static final int MATCH = 3;
    public static final int MATCH_LIVE = 4;
    public static final int ROW = 5;
    public static final int STANDING = 6;
    public static final int EVENT = 7;
    public static final int INFO = 8;
    public static final int TEXT = 9;
    public static final int BANNER = 10;
    public static final int EMPTY = 11;
    public static final int ACTION = 12;
    public static final int MATCH_HEADER = 13;
    public static final int HERO = 14;

    /** Puce de filtre / onglet / jour. */
    public static class Chip {
        public final String label;
        public String sub;
        public String count;
        @DrawableRes public int icon;
        public boolean selected;
        public boolean live;
        public final Runnable onClick;

        public Chip(String label, boolean selected, Runnable onClick) {
            this.label = label;
            this.selected = selected;
            this.onClick = onClick;
        }
    }

    public final int type;
    public String title, subtitle, trailing, badge, actionLabel;
    @DrawableRes public int icon;
    @ColorRes public int accent;
    public boolean highlighted, starred, showStar, showChevron = true;
    public Team team;                 // écusson
    public String crestText;          // écusson sans équipe (initiales)
    public int crestColor;
    public String imageUri;
    public MatchDetails match;
    public MatchEvent event;
    public StandingRow standing;
    public boolean header;            // ligne d'en-tête du classement
    public boolean qualified;         // zone de qualification
    public String scorersHome, scorersAway;
    public List<Chip> chips = new ArrayList<>();
    public String[] stats;            // HERO : valeur1, libellé1, valeur2, libellé2, valeur3, libellé3
    public Runnable onClick, onStar, onLongClick, onAction, onImage, onHome, onAway;

    private FeedItem(int type) {
        this.type = type;
    }

    public static FeedItem of(int type) {
        return new FeedItem(type);
    }

    public static FeedItem section(String title, String tag, @ColorRes int accent) {
        FeedItem i = new FeedItem(SECTION);
        i.title = title;
        i.badge = tag;
        i.accent = accent;
        i.showChevron = false;
        return i;
    }

    public static FeedItem row(String title, String subtitle) {
        FeedItem i = new FeedItem(ROW);
        i.title = title;
        i.subtitle = subtitle;
        return i;
    }

    public static FeedItem info(String label, String value) {
        FeedItem i = new FeedItem(INFO);
        i.title = label;
        i.subtitle = value;
        return i;
    }

    public static FeedItem text(String text) {
        FeedItem i = new FeedItem(TEXT);
        i.title = text;
        return i;
    }

    public static FeedItem banner(String text) {
        FeedItem i = new FeedItem(BANNER);
        i.title = text;
        return i;
    }

    public static FeedItem empty(@DrawableRes int icon, String title, String message) {
        FeedItem i = new FeedItem(EMPTY);
        i.icon = icon;
        i.title = title;
        i.subtitle = message;
        return i;
    }

    public static FeedItem action(String label, @DrawableRes int icon, Runnable onClick) {
        FeedItem i = new FeedItem(ACTION);
        i.title = label;
        i.icon = icon;
        i.onClick = onClick;
        return i;
    }

    public static FeedItem match(MatchDetails m) {
        FeedItem i = new FeedItem(m.match.status == com.dzleague.app.model.MatchStatus.LIVE ? MATCH_LIVE : MATCH);
        i.match = m;
        return i;
    }

    public static FeedItem chips(List<Chip> chips) {
        FeedItem i = new FeedItem(CHIPS);
        i.chips = chips;
        return i;
    }
}
