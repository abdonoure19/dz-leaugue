package com.dzleague.app.ui.leagues;

import android.os.Bundle;

import com.dzleague.app.ui.common.StepFragment;

/** Version provisoire : l'écran complet arrive à l'étape B. */
public class LeagueFragment extends StepFragment {

    public static LeagueFragment newInstance(long id) {
        LeagueFragment f = new LeagueFragment();
        Bundle args = new Bundle();
        args.putLong("id", id);
        f.setArguments(args);
        return f;
    }

    public LeagueFragment() {
        super("Ligue", "B", false);
    }
}
