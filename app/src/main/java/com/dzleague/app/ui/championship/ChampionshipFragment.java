package com.dzleague.app.ui.championship;

import android.os.Bundle;

import com.dzleague.app.ui.common.StepFragment;

/** Version provisoire : l'écran complet arrive à l'étape B. */
public class ChampionshipFragment extends StepFragment {

    public static ChampionshipFragment newInstance(long id) {
        ChampionshipFragment f = new ChampionshipFragment();
        Bundle args = new Bundle();
        args.putLong("id", id);
        f.setArguments(args);
        return f;
    }

    public ChampionshipFragment() {
        super("Championnat", "B", false);
    }
}
