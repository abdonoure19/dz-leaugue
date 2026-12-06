package com.dzleague.app.ui.profile;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.dzleague.app.R;
import com.dzleague.app.domain.RolePolicy;
import com.dzleague.app.model.Role;
import com.dzleague.app.model.Team;
import com.dzleague.app.model.User;
import com.dzleague.app.ui.common.FeedFragment;
import com.dzleague.app.ui.common.FeedItem;
import com.dzleague.app.ui.common.FormDialog;
import com.dzleague.app.ui.common.Fmt;
import com.dzleague.app.ui.common.Labels;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Administration : utilisateurs, rôles et équipes gérées. */
public class UsersFragment extends FeedFragment {

    private LiveData<List<User>> users;
    private LiveData<List<Team>> teams;

    @Override
    protected void onReady(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setTitle(R.string.users_manage);
        setSubtitle(getString(R.string.users_manage_hint));
        users = app.session.users();
        teams = app.teams.teams();
        observe(users);
        observe(teams);
    }

    @Override
    protected List<FeedItem> build() {
        List<FeedItem> items = new ArrayList<>();
        if (!RolePolicy.canManageUsers(actor())) {
            items.add(emptyItem(R.drawable.ic_shield, R.string.err_forbidden, 0));
            return items;
        }
        items.add(FeedItem.banner(getString(R.string.users_note)));
        Map<Long, Team> teamById = new HashMap<>();
        List<Team> teamList = teams.getValue() == null ? new ArrayList<>() : teams.getValue();
        for (Team t : teamList) teamById.put(t.id, t);
        List<User> list = users.getValue();
        if (list == null) return items;
        for (User u : list) {
            String sub = "@" + u.username + " • " + getString(R.string.since, Fmt.date(u.createdAt));
            if (u.teamId != null && teamById.get(u.teamId) != null) sub += " • " + teamById.get(u.teamId).name;
            FeedItem row = FeedItem.row(u.displayName, sub);
            row.icon = u.role == Role.ADMIN ? R.drawable.ic_shield : R.drawable.ic_person;
            row.accent = u.role == Role.ADMIN ? R.color.tertiary : R.color.primary;
            row.badge = Labels.role(requireContext(), u.role);
            row.onClick = () -> editRole(u, teamList);
            items.add(row);
        }
        return items;
    }

    private void editRole(User u, List<Team> teams) {
        Role[] roles = Role.values();
        FormDialog.pick(requireContext(), getString(R.string.role_for, u.displayName), Labels.all(requireContext(), roles), i -> {
            Role role = roles[i];
            if (role != Role.TEAM_MANAGER) {
                app.session.setRole(u.id, role, null, done(R.string.role_updated));
                return;
            }
            if (teams.isEmpty()) {
                message(getString(R.string.teams_empty));
                return;
            }
            String[] names = new String[teams.size()];
            for (int k = 0; k < names.length; k++) names[k] = teams.get(k).name;
            FormDialog.pick(requireContext(), getString(R.string.choose_team), names,
                    k -> app.session.setRole(u.id, role, teams.get(k).id, done(R.string.role_updated)));
        });
    }
}
