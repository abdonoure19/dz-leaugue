package com.dzleague.app.ui.common;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dzleague.app.R;

import java.util.ArrayList;
import java.util.List;

/** Écran provisoire : annonce l'étape du projet qui apporte l'écran complet. Supprimé à l'étape E. */
public abstract class StepFragment extends FeedFragment {

    private final String name, step;
    private final boolean root;

    protected StepFragment(String name, String step, boolean root) {
        this.name = name;
        this.step = step;
        this.root = root;
    }

    @Override
    protected boolean isRoot() {
        return root;
    }

    @Override
    protected void onReady(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setTitle(name);
    }

    @Override
    protected List<FeedItem> build() {
        List<FeedItem> items = new ArrayList<>();
        items.add(FeedItem.empty(R.drawable.ic_calendar, "Disponible à l'étape " + step, "Cet écran n'est pas encore dans cette version."));
        return items;
    }
}
