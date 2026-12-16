package com.dzleague.app.ui.team;

import android.os.Bundle;

import com.dzleague.app.ui.common.StepFragment;

/** Version provisoire : l'écran complet arrive à l'étape C. */
public class TeamFragment extends StepFragment {

    public static TeamFragment newInstance(long id) {
        TeamFragment f = new TeamFragment();
        Bundle args = new Bundle();
        args.putLong("id", id);
        f.setArguments(args);
        return f;
    }

    public TeamFragment() {
        super("Équipe", "C", false);
    }
}
