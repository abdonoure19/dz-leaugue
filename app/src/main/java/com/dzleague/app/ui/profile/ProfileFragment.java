package com.dzleague.app.ui.profile;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.dzleague.app.BuildConfig;
import com.dzleague.app.MainActivity;
import com.dzleague.app.R;
import com.dzleague.app.data.demo.DataMaintenance;
import com.dzleague.app.domain.RolePolicy;
import com.dzleague.app.model.League;
import com.dzleague.app.model.Role;
import com.dzleague.app.model.Team;
import com.dzleague.app.model.User;
import com.dzleague.app.ui.common.FeedFragment;
import com.dzleague.app.ui.common.FeedItem;
import com.dzleague.app.ui.common.FormDialog;
import com.dzleague.app.ui.common.Labels;
import com.dzleague.app.ui.leagues.LeagueFragment;
import com.dzleague.app.ui.team.TeamForms;
import com.dzleague.app.ui.team.TeamFragment;

import java.util.ArrayList;
import java.util.List;

/** Profil, espace selon le rôle et paramètres de l'application. */
public class ProfileFragment extends FeedFragment {

    private static final int[] REMINDER_MINUTES = {15, 30, 60, 120, 1440};

    private LiveData<List<League>> leagues;
    private LiveData<List<Team>> teams;

    @Override
    protected boolean isRoot() {
        return true;
    }

    @Override
    protected void onReady(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setTitle(R.string.profile_title);
        leagues = app.competitions.leagues();
        teams = app.teams.teams();
        observe(leagues);
        observe(teams);
    }

    @Override
    protected List<FeedItem> build() {
        List<FeedItem> items = new ArrayList<>();
        User me = user();
        FeedItem hero = FeedItem.of(FeedItem.HERO);
        if (me == null) {
            hero.title = getString(R.string.guest);
            hero.subtitle = getString(R.string.guest_hint);
            hero.icon = R.drawable.ic_person;
            items.add(hero);
            items.add(FeedItem.action(getString(R.string.login), R.drawable.ic_person, () -> AuthDialogs.login(requireContext())));
            items.add(FeedItem.action(getString(R.string.register), R.drawable.ic_add, () -> AuthDialogs.register(requireContext())));
            setMenu(null);
        } else {
            hero.title = me.displayName;
            hero.subtitle = "@" + me.username;
            hero.crestText = initials(me.displayName);
            hero.badge = Labels.role(requireContext(), me.role);
            items.add(hero);
            List<MenuAction> menu = new ArrayList<>();
            menu.add(new MenuAction(getString(R.string.profile_edit), () -> AuthDialogs.editName(requireContext(), me.displayName)));
            menu.add(new MenuAction(getString(R.string.password_change), () -> AuthDialogs.changePassword(requireContext())));
            menu.add(new MenuAction(getString(R.string.logout), () -> app.session.logout()));
            setMenu(menu);
            addRoleSpace(items, me);
            items.add(FeedItem.action(getString(R.string.logout), R.drawable.ic_logout, () -> app.session.logout()));
        }
        addSettings(items, me);
        return items;
    }

    private void addRoleSpace(List<FeedItem> items, User me) {
        if (me.role == Role.ADMIN) {
            items.add(section(R.string.admin_space));
            items.add(link(R.string.users_manage, R.string.users_manage_hint, R.drawable.ic_group, () -> open(new UsersFragment())));
            items.add(link(R.string.global_stats, R.string.global_stats_hint, R.drawable.ic_bar_chart, () -> open(new StatsFragment())));
        }
        if (me.role == Role.ORGANIZER || me.role == Role.ADMIN) {
            List<FeedItem> mine = new ArrayList<>();
            if (leagues.getValue() != null) {
                for (League l : leagues.getValue()) {
                    boolean managed = RolePolicy.canManageLeague(actor(), l.organizerId == null ? 0 : l.organizerId);
                    if (!managed || (me.role == Role.ADMIN && l.organizerId != null)) continue;
                    FeedItem row = FeedItem.row(l.name, l.wilaya);
                    row.icon = R.drawable.ic_trophy;
                    row.onClick = () -> open(LeagueFragment.newInstance(l.id));
                    mine.add(row);
                }
            }
            items.add(section(me.role == Role.ADMIN ? R.string.leagues_direct : R.string.my_leagues));
            if (mine.isEmpty()) items.add(emptyItem(R.drawable.ic_trophy, R.string.my_leagues_empty, 0));
            items.addAll(mine);
            if (me.role == Role.ORGANIZER) {
                items.add(link(R.string.global_stats, R.string.organizer_stats_hint, R.drawable.ic_bar_chart,
                        () -> open(new StatsFragment())));
            }
        }
        if (me.role == Role.TEAM_MANAGER) {
            items.add(section(R.string.my_team));
            Team team = null;
            if (me.teamId != null && teams.getValue() != null) {
                for (Team t : teams.getValue()) if (t.id == me.teamId) team = t;
            }
            if (team == null) {
                items.add(FeedItem.empty(R.drawable.ic_group, getString(R.string.my_team_none), getString(R.string.my_team_none_hint)));
                items.add(FeedItem.action(getString(R.string.team_create_mine), R.drawable.ic_add,
                        () -> TeamForms.editTeam(requireContext(), null)));
            } else {
                final Team t = team;
                FeedItem row = FeedItem.row(t.name, t.commune);
                row.team = t;
                row.imageUri = t.logoUri;
                row.onClick = () -> open(TeamFragment.newInstance(t.id));
                items.add(row);
            }
        }
    }

    private void addSettings(List<FeedItem> items, User me) {
        items.add(section(R.string.settings));
        boolean enabled = app.settings.notificationsEnabled();
        FeedItem notif = FeedItem.info(getString(R.string.setting_notifications),
                getString(enabled ? R.string.enabled : R.string.disabled));
        notif.highlighted = enabled;
        notif.onClick = () -> {
            boolean now = !app.settings.notificationsEnabled();
            app.settings.setNotificationsEnabled(now);
            if (now) ((MainActivity) requireActivity()).requestNotificationPermission();
            app.executors.io(app.reminders::rescheduleAllSync);
            requestRender();
        };
        items.add(notif);
        int minutes = app.settings.reminderMinutes();
        FeedItem reminder = FeedItem.info(getString(R.string.setting_reminder), reminderLabel(minutes));
        reminder.onClick = () -> {
            String[] labels = new String[REMINDER_MINUTES.length];
            for (int i = 0; i < labels.length; i++) labels[i] = reminderLabel(REMINDER_MINUTES[i]);
            FormDialog.pick(requireContext(), getString(R.string.setting_reminder), labels, i -> {
                app.settings.setReminderMinutes(REMINDER_MINUTES[i]);
                app.executors.io(app.reminders::rescheduleAllSync);
                requestRender();
            });
        };
        items.add(reminder);

        items.add(section(R.string.data_section));
        items.add(FeedItem.info(getString(R.string.data_mode), getString(R.string.data_mode_local)));
        items.add(FeedItem.info(getString(R.string.data_demo),
                getString(app.settings.demoDataLoaded() ? R.string.yes : R.string.no)));
        if (me != null && me.role == Role.ADMIN) {
            items.add(FeedItem.action(getString(R.string.demo_reload), R.drawable.ic_swap, () -> FormDialog.confirm(requireContext(),
                    getString(R.string.demo_reload), getString(R.string.demo_reload_msg),
                    () -> DataMaintenance.reloadDemo(app, done(R.string.demo_reloaded)))));
            items.add(FeedItem.action(getString(R.string.start_empty), R.drawable.ic_delete, () -> FormDialog.confirm(requireContext(),
                    getString(R.string.start_empty), getString(R.string.start_empty_msg),
                    () -> DataMaintenance.startEmpty(app, done(R.string.start_empty_done)))));
        } else {
            items.add(FeedItem.banner(getString(R.string.data_admin_only)));
        }
        items.add(section(R.string.about));
        items.add(FeedItem.info(getString(R.string.version), BuildConfig.VERSION_NAME));
        items.add(FeedItem.text(getString(R.string.about_text)));
    }

    private FeedItem link(int title, int subtitle, int icon, Runnable onClick) {
        FeedItem row = FeedItem.row(getString(title), getString(subtitle));
        row.icon = icon;
        row.onClick = onClick;
        return row;
    }

    private String reminderLabel(int minutes) {
        if (minutes >= 1440) return getString(R.string.reminder_day);
        if (minutes >= 60) return getResources().getQuantityString(R.plurals.reminder_hours, minutes / 60, minutes / 60);
        return getString(R.string.reminder_minutes, minutes);
    }

    private static String initials(String name) {
        StringBuilder sb = new StringBuilder();
        if (name != null) {
            for (String part : name.trim().split("\\s+")) {
                if (!part.isEmpty()) sb.append(Character.toUpperCase(part.charAt(0)));
                if (sb.length() == 2) break;
            }
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }
}
