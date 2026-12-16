package com.dzleague.app.ui.match;

import android.os.Bundle;

import com.dzleague.app.ui.common.StepFragment;

/** Version provisoire : l'écran complet arrive à l'étape D. */
public class MatchFragment extends StepFragment {

    public static MatchFragment newInstance(long id) {
        MatchFragment f = new MatchFragment();
        Bundle args = new Bundle();
        args.putLong("id", id);
        f.setArguments(args);
        return f;
    }

    public MatchFragment() {
        super("Match", "D", false);
    }
}
