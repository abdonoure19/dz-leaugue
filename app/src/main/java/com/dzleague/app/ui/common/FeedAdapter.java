package com.dzleague.app.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.dzleague.app.R;
import com.dzleague.app.domain.StandingRow;
import com.dzleague.app.model.EventType;
import com.dzleague.app.model.Match;
import com.dzleague.app.model.MatchDetails;
import com.dzleague.app.model.MatchEvent;
import com.dzleague.app.model.MatchStatus;
import com.dzleague.app.util.UiUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur unique de l'application : barre de dates, filtres, sections, cartes de match
 * (reprises de l'écran d'accueil d'origine), lignes génériques, classement, événements…
 */
public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.Holder> {

    private final List<FeedItem> items = new ArrayList<>();

    public void submit(List<FeedItem> newItems) {
        final List<FeedItem> old = new ArrayList<>(items);
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return old.size(); }
            @Override public int getNewListSize() { return newItems.size(); }
            @Override public boolean areItemsTheSame(int o, int n) { return key(old.get(o)).equals(key(newItems.get(n))); }
            @Override public boolean areContentsTheSame(int o, int n) { return false; }
        });
        items.clear();
        items.addAll(newItems);
        diff.dispatchUpdatesTo(this);
    }

    private static String key(FeedItem i) {
        switch (i.type) {
            case FeedItem.MATCH:
            case FeedItem.MATCH_LIVE:
            case FeedItem.MATCH_HEADER:
                return i.type + ":" + i.match.match.id;
            case FeedItem.EVENT:
                return i.type + ":" + i.event.id;
            case FeedItem.STANDING:
                return i.type + ":" + (i.header ? "h" + i.title : i.standing.teamId + ":" + i.title);
            default:
                return i.type + ":" + i.title + ":" + i.subtitle;
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case FeedItem.DATES: return new DatesHolder(inf.inflate(R.layout.item_dates, parent, false));
            case FeedItem.CHIPS: return new ChipsHolder(inf.inflate(R.layout.item_chips, parent, false));
            case FeedItem.SECTION: return new SectionHolder(inf.inflate(R.layout.item_league, parent, false));
            case FeedItem.MATCH_LIVE: return new LiveHolder(inf.inflate(R.layout.item_match_live, parent, false));
            case FeedItem.MATCH: return new MatchHolder(inf.inflate(R.layout.item_match, parent, false));
            case FeedItem.STANDING: return new StandingHolder(inf.inflate(R.layout.item_standing, parent, false));
            case FeedItem.EVENT: return new EventHolder(inf.inflate(R.layout.item_event, parent, false));
            case FeedItem.INFO: return new InfoHolder(inf.inflate(R.layout.item_info, parent, false));
            case FeedItem.TEXT: return new TextHolder(inf.inflate(R.layout.item_text, parent, false));
            case FeedItem.BANNER: return new BannerHolder(inf.inflate(R.layout.item_banner, parent, false));
            case FeedItem.EMPTY: return new EmptyHolder(inf.inflate(R.layout.item_empty, parent, false));
            case FeedItem.ACTION: return new ActionHolder(inf.inflate(R.layout.item_action, parent, false));
            case FeedItem.MATCH_HEADER: return new MatchHeaderHolder(inf.inflate(R.layout.item_match_header, parent, false));
            case FeedItem.HERO: return new HeroHolder(inf.inflate(R.layout.item_hero, parent, false));
            default: return new RowHolder(inf.inflate(R.layout.item_row, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(items.get(position));
    }

    // ==================================================================
    abstract static class Holder extends RecyclerView.ViewHolder {
        Holder(View v) {
            super(v);
        }

        abstract void bind(FeedItem item);

        Context ctx() {
            return itemView.getContext();
        }

        int color(int res) {
            return ContextCompat.getColor(ctx(), res);
        }

        static void click(View v, Runnable r) {
            if (r == null) {
                v.setOnClickListener(null);
                v.setClickable(false);
            } else {
                v.setOnClickListener(x -> r.run());
            }
        }

        static void text(TextView v, CharSequence s) {
            v.setText(s);
            v.setVisibility(s == null || s.length() == 0 ? View.GONE : View.VISIBLE);
        }
    }

    // ------------------------------------------------------------ barre de dates
    static class DatesHolder extends Holder {
        final LinearLayout container;
        final View btnCalendar;

        DatesHolder(View v) {
            super(v);
            container = v.findViewById(R.id.dayContainer);
            btnCalendar = v.findViewById(R.id.btnCalendar);
        }

        @Override
        void bind(FeedItem item) {
            container.removeAllViews();
            LayoutInflater inf = LayoutInflater.from(ctx());
            View selectedView = null;
            for (FeedItem.Chip chip : item.chips) {
                View tab = inf.inflate(R.layout.item_date_tab, container, false);
                ((TextView) tab.findViewById(R.id.tvDayTitle)).setText(chip.label);
                ((TextView) tab.findViewById(R.id.tvDaySub)).setText(chip.sub);
                ((TextView) tab.findViewById(R.id.tvDayCount)).setText(chip.count);
                tab.setSelected(chip.selected);
                tab.setOnClickListener(x -> chip.onClick.run());
                container.addView(tab);
                if (chip.selected) selectedView = tab;
            }
            click(btnCalendar, item.onAction);
            final View target = selectedView;
            if (target != null) {
                itemView.post(() -> {
                    View scroll = itemView.findViewById(R.id.scrollDays);
                    scroll.scrollTo(Math.max(0, target.getLeft() - scroll.getWidth() / 2 + target.getWidth() / 2), 0);
                });
            }
        }
    }

    // ------------------------------------------------------------ puces
    static class ChipsHolder extends Holder {
        final LinearLayout container;

        ChipsHolder(View v) {
            super(v);
            container = v.findViewById(R.id.chipContainer);
        }

        @Override
        void bind(FeedItem item) {
            container.removeAllViews();
            LayoutInflater inf = LayoutInflater.from(ctx());
            for (FeedItem.Chip chip : item.chips) {
                View view = inf.inflate(R.layout.item_filter_chip, container, false);
                TextView label = view.findViewById(R.id.tvChip);
                ImageView icon = view.findViewById(R.id.ivChipIcon);
                label.setText(chip.count == null ? chip.label : chip.label + " (" + chip.count + ")");
                if (chip.live) {
                    view.setBackgroundResource(R.drawable.bg_chip_live);
                    label.setTextColor(ContextCompat.getColorStateList(ctx(), R.color.chip_text_live));
                }
                if (chip.icon != 0) {
                    icon.setImageResource(chip.icon);
                    icon.setVisibility(View.VISIBLE);
                    if (chip.live) icon.setImageTintList(ContextCompat.getColorStateList(ctx(), R.color.chip_text_live));
                }
                view.setSelected(chip.selected);
                view.setOnClickListener(x -> chip.onClick.run());
                container.addView(view);
            }
        }
    }

    // ------------------------------------------------------------ section (en-tête de ligue)
    static class SectionHolder extends Holder {
        final View accent, chevron;
        final TextView name, tag;

        SectionHolder(View v) {
            super(v);
            accent = v.findViewById(R.id.viewAccent);
            name = v.findViewById(R.id.tvLeagueName);
            tag = v.findViewById(R.id.tvLeagueTag);
            chevron = ((ViewGroup) v).getChildAt(((ViewGroup) v).getChildCount() - 1);
        }

        @Override
        void bind(FeedItem item) {
            name.setText(item.title);
            text(tag, item.badge);
            int accentColor = color(item.accent == 0 ? R.color.primary : item.accent);
            ViewCompat.setBackgroundTintList(accent, ColorStateList.valueOf(accentColor));
            if (item.highlighted) {
                ViewCompat.setBackgroundTintList(tag, ColorStateList.valueOf(color(R.color.tertiary_15)));
                tag.setTextColor(color(R.color.tertiary));
            } else {
                ViewCompat.setBackgroundTintList(tag, ColorStateList.valueOf(color(R.color.surface_container_highest)));
                tag.setTextColor(color(R.color.on_surface_variant));
            }
            chevron.setVisibility(item.onClick != null ? View.VISIBLE : View.GONE);
            click(itemView, item.onClick);
        }
    }

    // ------------------------------------------------------------ carte de match
    static class MatchHolder extends Holder {
        final View dotWarm, layoutScore, btnAction;
        final ImageView ivClock, ivStar, ivChevron;
        final TextView badge, time, stadium, homeCrest, homeName, vs, awayCrest, awayName, scoreHome, scoreAway,
                footerLeft, action;

        MatchHolder(View v) {
            super(v);
            dotWarm = v.findViewById(R.id.dotWarm);
            layoutScore = v.findViewById(R.id.layoutScore);
            btnAction = v.findViewById(R.id.btnAction);
            ivClock = v.findViewById(R.id.ivClock);
            ivStar = v.findViewById(R.id.ivStar);
            ivChevron = v.findViewById(R.id.ivActionChevron);
            badge = v.findViewById(R.id.tvBadge);
            time = v.findViewById(R.id.tvTime);
            stadium = v.findViewById(R.id.tvStadium);
            homeCrest = v.findViewById(R.id.tvHomeCrest);
            homeName = v.findViewById(R.id.tvHomeName);
            vs = v.findViewById(R.id.tvVs);
            awayCrest = v.findViewById(R.id.tvAwayCrest);
            awayName = v.findViewById(R.id.tvAwayName);
            scoreHome = v.findViewById(R.id.tvScoreHome);
            scoreAway = v.findViewById(R.id.tvScoreAway);
            footerLeft = v.findViewById(R.id.tvFooterLeft);
            action = v.findViewById(R.id.tvAction);
        }

        @Override
        void bind(FeedItem item) {
            MatchDetails d = item.match;
            Match m = d.match;
            int white = color(R.color.white), variant = color(R.color.on_surface_variant);
            int primary = color(R.color.primary), tertiary = color(R.color.tertiary);
            boolean upcoming = m.status == MatchStatus.SCHEDULED;
            boolean finished = m.status == MatchStatus.FINISHED;

            dotWarm.setVisibility(View.GONE);
            ivClock.setVisibility(upcoming ? View.VISIBLE : View.GONE);
            String b = MatchUi.badge(ctx(), m);
            text(badge, b);
            if (b != null) {
                if (m.status == MatchStatus.CANCELLED) {
                    badge.setBackgroundResource(R.drawable.bg_badge_error);
                    badge.setTextColor(color(R.color.error));
                } else if (finished && m.resultValidated) {
                    badge.setBackgroundResource(R.drawable.bg_badge_neutral);
                    badge.setTextColor(color(R.color.on_surface));
                } else {
                    badge.setBackgroundResource(R.drawable.bg_badge_warm);
                    badge.setTextColor(tertiary);
                }
            }
            boolean today = Fmt.sameDay(m.kickoff, System.currentTimeMillis());
            time.setVisibility(View.VISIBLE);
            time.setText(!Fmt.hasTime(m.kickoff) ? Fmt.date(m.kickoff)
                    : today ? Fmt.time(m.kickoff) : Fmt.day(m.kickoff) + " • " + Fmt.time(m.kickoff));
            time.setTextColor(upcoming ? white : variant);
            time.setTypeface(Typeface.DEFAULT, upcoming ? Typeface.BOLD : Typeface.NORMAL);
            stadium.setText(m.stadium);

            ivStar.setVisibility(item.showStar ? View.VISIBLE : View.GONE);
            ivStar.setSelected(item.starred);
            click(ivStar, item.onStar);
            ivStar.setContentDescription(ctx().getString(R.string.favorite));

            UiUtils.applyCrest(homeCrest, d.home);
            UiUtils.applyCrest(awayCrest, d.away);
            homeName.setText(d.home == null ? "?" : d.home.name);
            awayName.setText(d.away == null ? "?" : d.away.name);

            if (finished) {
                vs.setVisibility(View.GONE);
                layoutScore.setVisibility(View.VISIBLE);
                scoreHome.setText(String.valueOf(m.homeScore));
                scoreAway.setText(String.valueOf(m.awayScore));
                long winner = m.winnerId();
                boolean draw = winner == 0;
                scoreHome.setTextColor(winner == m.homeTeamId ? primary : variant);
                scoreAway.setTextColor(winner == m.awayTeamId ? primary : variant);
                style(homeName, draw || winner == m.homeTeamId, white, variant);
                style(awayName, draw || winner == m.awayTeamId, white, variant);
            } else {
                vs.setVisibility(View.VISIBLE);
                layoutScore.setVisibility(View.GONE);
                vs.setTextColor(m.status == MatchStatus.SCHEDULED ? variant : tertiary);
                style(homeName, m.status != MatchStatus.CANCELLED, white, variant);
                style(awayName, m.status != MatchStatus.CANCELLED, white, variant);
            }
            footerLeft.setText(item.subtitle);
            action.setText(item.actionLabel != null ? item.actionLabel : ctx().getString(R.string.details));
            int actionColor = item.highlighted ? primary : variant;
            action.setTextColor(actionColor);
            ivChevron.setColorFilter(actionColor);
            click(btnAction, item.onClick);
            click(itemView, item.onClick);
        }

        private static void style(TextView tv, boolean strong, int strongColor, int weakColor) {
            tv.setTextColor(strong ? strongColor : weakColor);
            tv.setTypeface(Typeface.DEFAULT, strong ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    // ------------------------------------------------------------ carte de match en direct
    static class LiveHolder extends Holder {
        final TextView status, period, stadium, homeCrest, homeName, homeSub, awayCrest, awayName, awaySub,
                scoreHome, scoreAway, scorersHome, scorersAway;
        final View btnDetails;

        LiveHolder(View v) {
            super(v);
            status = v.findViewById(R.id.tvStatus);
            period = v.findViewById(R.id.tvPeriod);
            stadium = v.findViewById(R.id.tvStadium);
            homeCrest = v.findViewById(R.id.tvHomeCrest);
            homeName = v.findViewById(R.id.tvHomeName);
            homeSub = v.findViewById(R.id.tvHomeSub);
            awayCrest = v.findViewById(R.id.tvAwayCrest);
            awayName = v.findViewById(R.id.tvAwayName);
            awaySub = v.findViewById(R.id.tvAwaySub);
            scoreHome = v.findViewById(R.id.tvScoreHome);
            scoreAway = v.findViewById(R.id.tvScoreAway);
            scorersHome = v.findViewById(R.id.tvScorersHome);
            scorersAway = v.findViewById(R.id.tvScorersAway);
            btnDetails = v.findViewById(R.id.btnDetails);
            UiUtils.pulse(v.findViewById(R.id.dotLive));
            UiUtils.pulse(v.findViewById(R.id.dotComments));
        }

        @Override
        void bind(FeedItem item) {
            MatchDetails d = item.match;
            Match m = d.match;
            long now = System.currentTimeMillis();
            status.setText(MatchUi.liveLabel(ctx(), m, now));
            period.setText(MatchUi.period(ctx(), m, now));
            stadium.setText(m.stadium);
            UiUtils.applyCrest(homeCrest, d.home);
            UiUtils.applyCrest(awayCrest, d.away);
            homeName.setText(d.home == null ? "?" : d.home.name);
            awayName.setText(d.away == null ? "?" : d.away.name);
            homeSub.setText(d.home == null ? "" : d.home.commune);
            awaySub.setText(d.away == null ? "" : d.away.commune);
            scoreHome.setText(String.valueOf(m.homeScore));
            scoreAway.setText(String.valueOf(m.awayScore));
            scorersHome.setText(item.scorersHome == null ? "" : item.scorersHome);
            scorersAway.setText(item.scorersAway == null ? "" : item.scorersAway);
            click(itemView, item.onClick);
            click(btnDetails, item.onClick);
        }
    }

    // ------------------------------------------------------------ ligne générique
    static class RowHolder extends Holder {
        final TextView crest, title, subtitle, badge, trailing;
        final ImageView icon, image, chevron;
        final View star;

        RowHolder(View v) {
            super(v);
            crest = v.findViewById(R.id.tvCrest);
            icon = v.findViewById(R.id.ivIcon);
            image = v.findViewById(R.id.ivImage);
            title = v.findViewById(R.id.tvTitle);
            subtitle = v.findViewById(R.id.tvSubtitle);
            badge = v.findViewById(R.id.tvBadge);
            trailing = v.findViewById(R.id.tvTrailing);
            star = v.findViewById(R.id.btnRowStar);
            chevron = v.findViewById(R.id.ivChevron);
        }

        @Override
        void bind(FeedItem item) {
            title.setText(item.title);
            text(subtitle, item.subtitle);
            text(badge, item.badge);
            badge.setTextColor(color(item.highlighted ? R.color.tertiary : R.color.on_surface_variant));
            text(trailing, item.trailing);
            boolean hasImage = UiUtils.showImage(image, item.imageUri);
            if (item.team != null) {
                crest.setVisibility(View.VISIBLE);
                UiUtils.applyCrest(crest, item.team);
                icon.setVisibility(View.GONE);
            } else if (item.crestText != null) {
                crest.setVisibility(View.VISIBLE);
                UiUtils.applyCrest(crest, item.crestText, item.crestColor == 0 ? color(R.color.primary) : item.crestColor);
                icon.setVisibility(View.GONE);
            } else if (item.icon != 0) {
                int tint = color(item.accent == 0 ? R.color.primary : item.accent);
                crest.setVisibility(View.VISIBLE);
                UiUtils.applyCrest(crest, "", tint);
                icon.setImageResource(item.icon);
                icon.setImageTintList(ColorStateList.valueOf(tint));
                icon.setVisibility(View.VISIBLE);
            } else {
                crest.setVisibility(View.GONE);
                icon.setVisibility(View.GONE);
            }
            boolean showBlock = crest.getVisibility() == View.VISIBLE || hasImage;
            itemView.findViewById(R.id.layoutCrest).setVisibility(showBlock ? View.VISIBLE : View.GONE);
            star.setVisibility(item.showStar ? View.VISIBLE : View.GONE);
            star.setSelected(item.starred);
            click(star, item.onStar);
            chevron.setVisibility(item.onClick != null && item.showChevron ? View.VISIBLE : View.GONE);
            click(itemView, item.onClick);
            if (item.onLongClick != null) {
                itemView.setOnLongClickListener(x -> {
                    item.onLongClick.run();
                    return true;
                });
            } else {
                itemView.setOnLongClickListener(null);
            }
        }
    }

    // ------------------------------------------------------------ classement
    static class StandingHolder extends Holder {
        final TextView pos, crest, team, played, won, drawn, lost, goals, diff, points;
        final View qualif;

        StandingHolder(View v) {
            super(v);
            pos = v.findViewById(R.id.tvPos);
            crest = v.findViewById(R.id.tvCrest);
            team = v.findViewById(R.id.tvTeam);
            played = v.findViewById(R.id.tvPlayed);
            won = v.findViewById(R.id.tvWon);
            drawn = v.findViewById(R.id.tvDrawn);
            lost = v.findViewById(R.id.tvLost);
            goals = v.findViewById(R.id.tvGoals);
            diff = v.findViewById(R.id.tvDiff);
            points = v.findViewById(R.id.tvPoints);
            qualif = v.findViewById(R.id.viewQualif);
        }

        @Override
        void bind(FeedItem item) {
            Context c = ctx();
            TextView[] cells = {pos, team, played, won, drawn, lost, goals, diff};
            if (item.header) {
                pos.setText("#");
                crest.setBackground(null);
                crest.setText("");
                team.setText(c.getString(R.string.col_team));
                played.setText(c.getString(R.string.col_played));
                won.setText(c.getString(R.string.col_won));
                drawn.setText(c.getString(R.string.col_drawn));
                lost.setText(c.getString(R.string.col_lost));
                goals.setText(c.getString(R.string.col_goals));
                diff.setText(c.getString(R.string.col_diff));
                points.setText(c.getString(R.string.col_points));
                for (TextView t : cells) t.setTextColor(color(R.color.on_surface_variant));
                team.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
                qualif.setVisibility(View.INVISIBLE);
                click(itemView, null);
                return;
            }
            StandingRow r = item.standing;
            for (TextView t : cells) t.setTextColor(color(R.color.on_surface));
            pos.setText(String.valueOf(r.rank));
            UiUtils.applyCrest(crest, item.team);
            team.setText(item.team == null ? "?" : item.team.name);
            team.setTypeface(Typeface.DEFAULT, item.highlighted ? Typeface.BOLD : Typeface.NORMAL);
            played.setText(String.valueOf(r.played));
            won.setText(String.valueOf(r.won));
            drawn.setText(String.valueOf(r.drawn));
            lost.setText(String.valueOf(r.lost));
            goals.setText(r.goalsFor + ":" + r.goalsAgainst);
            int gd = r.goalDifference();
            diff.setText(gd > 0 ? "+" + gd : String.valueOf(gd));
            points.setText(String.valueOf(r.points));
            qualif.setVisibility(item.qualified ? View.VISIBLE : View.INVISIBLE);
            click(itemView, item.onClick);
        }
    }

    // ------------------------------------------------------------ événement de match
    static class EventHolder extends Holder {
        final TextView home, away, minute;
        final ImageView icon;

        EventHolder(View v) {
            super(v);
            home = v.findViewById(R.id.tvEventHome);
            away = v.findViewById(R.id.tvEventAway);
            minute = v.findViewById(R.id.tvEventMinute);
            icon = v.findViewById(R.id.ivEvent);
        }

        @Override
        void bind(FeedItem item) {
            MatchEvent e = item.event;
            boolean isHome = item.highlighted; // true = action de l'équipe à domicile
            home.setText(isHome ? item.title : "");
            away.setText(isHome ? "" : item.title);
            minute.setText(c(e.minute));
            int iconRes, tint;
            if (e.type == EventType.YELLOW_CARD) {
                iconRes = R.drawable.ic_card;
                tint = R.color.card_yellow;
            } else if (e.type == EventType.RED_CARD) {
                iconRes = R.drawable.ic_card;
                tint = R.color.card_red;
            } else if (e.type == EventType.SUBSTITUTION) {
                iconRes = R.drawable.ic_swap;
                tint = R.color.secondary;
            } else {
                iconRes = R.drawable.ic_soccer;
                tint = e.type == EventType.OWN_GOAL ? R.color.error : R.color.primary;
            }
            icon.setImageResource(iconRes);
            icon.setImageTintList(ColorStateList.valueOf(color(tint)));
            icon.setContentDescription(Labels.event(ctx(), e.type));
            click(itemView, item.onClick);
        }

        private static String c(int minute) {
            return minute + "'";
        }
    }

    // ------------------------------------------------------------ libellé / valeur
    static class InfoHolder extends Holder {
        final TextView label, value;

        InfoHolder(View v) {
            super(v);
            label = v.findViewById(R.id.tvLabel);
            value = v.findViewById(R.id.tvValue);
        }

        @Override
        void bind(FeedItem item) {
            label.setText(item.title);
            value.setText(item.subtitle);
            value.setTextColor(color(item.highlighted ? R.color.primary : R.color.on_surface));
            click(itemView, item.onClick);
        }
    }

    static class TextHolder extends Holder {
        final TextView text;

        TextHolder(View v) {
            super(v);
            text = v.findViewById(R.id.tvText);
        }

        @Override
        void bind(FeedItem item) {
            text.setText(item.title);
        }
    }

    static class BannerHolder extends Holder {
        final TextView text, action;

        BannerHolder(View v) {
            super(v);
            text = v.findViewById(R.id.tvBanner);
            action = v.findViewById(R.id.tvBannerAction);
        }

        @Override
        void bind(FeedItem item) {
            text.setText(item.title);
            text(action, item.onAction == null ? null : item.actionLabel);
            click(action, item.onAction);
        }
    }

    static class EmptyHolder extends Holder {
        final ImageView icon;
        final TextView title, message;
        final MaterialButton button;

        EmptyHolder(View v) {
            super(v);
            icon = v.findViewById(R.id.ivEmpty);
            title = v.findViewById(R.id.tvEmptyTitle);
            message = v.findViewById(R.id.tvEmptyMessage);
            button = v.findViewById(R.id.btnEmpty);
        }

        @Override
        void bind(FeedItem item) {
            icon.setImageResource(item.icon == 0 ? R.drawable.ic_info : item.icon);
            title.setText(item.title);
            text(message, item.subtitle);
            if (item.onAction != null && item.actionLabel != null) {
                button.setVisibility(View.VISIBLE);
                button.setText(item.actionLabel);
                button.setOnClickListener(x -> item.onAction.run());
            } else {
                button.setVisibility(View.GONE);
            }
        }
    }

    static class ActionHolder extends Holder {
        final MaterialButton button;

        ActionHolder(View v) {
            super(v);
            button = (MaterialButton) v;
        }

        @Override
        void bind(FeedItem item) {
            button.setText(item.title);
            if (item.icon != 0) button.setIconResource(item.icon);
            else button.setIcon(null);
            button.setOnClickListener(x -> item.onClick.run());
        }
    }

    // ------------------------------------------------------------ en-tête de match
    static class MatchHeaderHolder extends Holder {
        final TextView competition, status, homeCrest, homeName, awayCrest, awayName, score, when, stadium, note;
        final View dot, homeBlock, awayBlock;

        MatchHeaderHolder(View v) {
            super(v);
            competition = v.findViewById(R.id.tvMhCompetition);
            status = v.findViewById(R.id.tvMhStatus);
            homeCrest = v.findViewById(R.id.tvMhHomeCrest);
            homeName = v.findViewById(R.id.tvMhHomeName);
            awayCrest = v.findViewById(R.id.tvMhAwayCrest);
            awayName = v.findViewById(R.id.tvMhAwayName);
            score = v.findViewById(R.id.tvMhScore);
            when = v.findViewById(R.id.tvMhWhen);
            stadium = v.findViewById(R.id.tvMhStadium);
            note = v.findViewById(R.id.tvMhNote);
            dot = v.findViewById(R.id.dotMhLive);
            homeBlock = v.findViewById(R.id.layoutMhHome);
            awayBlock = v.findViewById(R.id.layoutMhAway);
            UiUtils.pulse(dot);
        }

        @Override
        void bind(FeedItem item) {
            MatchDetails d = item.match;
            Match m = d.match;
            Context c = ctx();
            long now = System.currentTimeMillis();
            competition.setText(item.subtitle);
            boolean live = m.status == MatchStatus.LIVE;
            dot.setVisibility(live ? View.VISIBLE : View.GONE);
            String st = live ? MatchUi.liveLabel(c, m, now) : Labels.status(c, m.status);
            if (m.status == MatchStatus.FINISHED) {
                st = c.getString(m.resultValidated ? R.string.result_validated : R.string.result_pending);
            }
            status.setText(st);
            status.setTextColor(color(live ? R.color.error : R.color.on_surface));
            UiUtils.applyCrest(homeCrest, d.home);
            UiUtils.applyCrest(awayCrest, d.away);
            homeName.setText(d.home == null ? "?" : d.home.name);
            awayName.setText(d.away == null ? "?" : d.away.name);
            boolean shootout = m.winnerTeamId != null && m.homeScore == m.awayScore;
            if (m.isPlayedOrLive()) {
                String s = m.homeScore + " - " + m.awayScore;
                if (shootout) s += "\n" + c.getString(R.string.shootout_short);
                score.setText(s);
                score.setTextSize(shootout ? 26 : 34);
            } else {
                score.setText(c.getString(R.string.vs));
                score.setTextSize(22);
            }
            when.setText(Fmt.longDay(m.kickoff) + (Fmt.hasTime(m.kickoff) ? " • " + Fmt.time(m.kickoff) : ""));
            stadium.setText(m.stadium);
            text(note, m.note);
            click(homeBlock, item.onHome);
            click(awayBlock, item.onAway);
        }
    }

    // ------------------------------------------------------------ en-tête profil (équipe, joueur…)
    static class HeroHolder extends Holder {
        final TextView crest, title, subtitle, meta;
        final ImageView icon, image;
        final View stats, crestBlock;
        final TextView[] values, labels;

        HeroHolder(View v) {
            super(v);
            crest = v.findViewById(R.id.tvHeroCrest);
            icon = v.findViewById(R.id.ivHeroIcon);
            image = v.findViewById(R.id.ivHeroImage);
            title = v.findViewById(R.id.tvHeroTitle);
            subtitle = v.findViewById(R.id.tvHeroSubtitle);
            meta = v.findViewById(R.id.tvHeroMeta);
            stats = v.findViewById(R.id.layoutStats);
            crestBlock = v.findViewById(R.id.layoutHeroCrest);
            values = new TextView[]{v.findViewById(R.id.tvStat1), v.findViewById(R.id.tvStat2), v.findViewById(R.id.tvStat3)};
            labels = new TextView[]{v.findViewById(R.id.tvStat1Label), v.findViewById(R.id.tvStat2Label),
                    v.findViewById(R.id.tvStat3Label)};
        }

        @Override
        void bind(FeedItem item) {
            title.setText(item.title);
            text(subtitle, item.subtitle);
            text(meta, item.badge);
            boolean hasImage = UiUtils.showImage(image, item.imageUri);
            if (item.team != null) {
                UiUtils.applyCrest(crest, item.team);
                icon.setVisibility(View.GONE);
            } else if (item.crestText != null) {
                UiUtils.applyCrest(crest, item.crestText, item.crestColor == 0 ? color(R.color.primary) : item.crestColor);
                icon.setVisibility(View.GONE);
            } else {
                UiUtils.applyCrest(crest, "", color(R.color.primary));
                icon.setImageResource(item.icon == 0 ? R.drawable.ic_trophy : item.icon);
                icon.setImageTintList(ColorStateList.valueOf(color(R.color.primary)));
                icon.setVisibility(hasImage ? View.GONE : View.VISIBLE);
            }
            crest.setVisibility(hasImage ? View.INVISIBLE : View.VISIBLE);
            click(crestBlock, item.onImage);
            if (item.stats != null && item.stats.length >= 6) {
                stats.setVisibility(View.VISIBLE);
                for (int i = 0; i < 3; i++) {
                    values[i].setText(item.stats[i * 2]);
                    labels[i].setText(item.stats[i * 2 + 1]);
                }
            } else {
                stats.setVisibility(View.GONE);
            }
        }
    }
}
