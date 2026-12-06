package com.dzleague.app.ui.common;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.dzleague.app.AppContainer;
import com.dzleague.app.MainActivity;
import com.dzleague.app.R;
import com.dzleague.app.data.repository.Callback;
import com.dzleague.app.domain.RolePolicy;
import com.dzleague.app.model.User;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Écran de base : en-tête (titre, retour, favori, menu d'actions), liste {@link FeedAdapter}
 * et bouton d'action principal. Chaque écran observe ses LiveData puis reconstruit sa liste.
 */
public abstract class FeedFragment extends Fragment {

    /** Action du menu « ⋮ » d'un écran. */
    public static final class MenuAction {
        final String label;
        final Runnable run;

        public MenuAction(String label, Runnable run) {
            this.label = label;
            this.run = run;
        }
    }

    protected AppContainer app;
    protected final FeedAdapter adapter = new FeedAdapter();
    protected EditText searchInput;

    private TextView title, subtitle;
    private ImageButton back, star, more;
    private ExtendedFloatingActionButton fab;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean renderPending;
    private long tickMillis;
    private final List<MenuAction> menu = new ArrayList<>();

    private final Runnable renderTask = () -> {
        renderPending = false;
        if (isAdded() && getView() != null) adapter.submit(build());
    };

    private final Runnable tickTask = new Runnable() {
        @Override
        public void run() {
            requestRender();
            if (tickMillis > 0) handler.postDelayed(this, tickMillis);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        app = AppContainer.get(requireContext());
        title = view.findViewById(R.id.tvScreenTitle);
        subtitle = view.findViewById(R.id.tvScreenSubtitle);
        back = view.findViewById(R.id.btnBack);
        star = view.findViewById(R.id.btnStar);
        more = view.findViewById(R.id.btnMore);
        fab = view.findViewById(R.id.fab);
        searchInput = view.findViewById(R.id.etSearch);
        RecyclerView recycler = view.findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);
        RecyclerView.ItemAnimator animator = recycler.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);

        back.setVisibility(isRoot() ? View.GONE : View.VISIBLE);
        back.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        more.setOnClickListener(this::showMenu);
        observe(app.session.currentUser()); // les droits changent l'affichage
        onReady(view, savedInstanceState);
        requestRender();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (tickMillis > 0) handler.postDelayed(tickTask, tickMillis);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(tickTask);
    }

    @Override
    public void onDestroyView() {
        handler.removeCallbacks(renderTask);
        handler.removeCallbacks(tickTask);
        super.onDestroyView();
    }

    /** Écran racine d'un onglet (pas de bouton retour). */
    protected boolean isRoot() {
        return false;
    }

    /** Branche les observateurs et l'en-tête. */
    protected abstract void onReady(@NonNull View view, @Nullable Bundle savedInstanceState);

    /** Construit la liste affichée à partir des valeurs courantes. */
    protected abstract List<FeedItem> build();

    // ------------------------------------------------------------------ aides

    protected <T> void observe(LiveData<T> data) {
        data.observe(getViewLifecycleOwner(), value -> requestRender());
    }

    protected void requestRender() {
        if (renderPending) return;
        renderPending = true;
        handler.post(renderTask);
    }

    /** Rafraîchissement périodique (minute des matchs en direct). */
    protected void enableTicker(long millis) {
        tickMillis = millis;
    }

    protected void setTitle(CharSequence text) {
        title.setText(text);
    }

    protected void setTitle(@StringRes int res) {
        title.setText(res);
    }

    protected void setSubtitle(CharSequence text) {
        subtitle.setText(text);
        subtitle.setVisibility(text == null || text.length() == 0 ? View.GONE : View.VISIBLE);
    }

    protected void setStar(boolean visible, boolean selected, Runnable onClick) {
        star.setVisibility(visible ? View.VISIBLE : View.GONE);
        star.setSelected(selected);
        star.setOnClickListener(v -> onClick.run());
    }

    /** Remplace les actions du menu « ⋮ » (masqué s'il n'y en a aucune). */
    protected void setMenu(List<MenuAction> actions) {
        menu.clear();
        if (actions != null) menu.addAll(actions);
        more.setVisibility(menu.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        for (int i = 0; i < menu.size(); i++) popup.getMenu().add(Menu.NONE, i, i, menu.get(i).label);
        popup.setOnMenuItemClickListener(item -> {
            menu.get(item.getItemId()).run.run();
            return true;
        });
        popup.show();
    }

    protected void setFab(@Nullable String label, @DrawableRes int icon, @Nullable Runnable onClick) {
        if (label == null || onClick == null) {
            fab.setVisibility(View.GONE);
            return;
        }
        fab.setText(label);
        fab.setIconResource(icon);
        fab.setOnClickListener(v -> onClick.run());
        fab.setVisibility(View.VISIBLE);
    }

    protected void open(Fragment fragment) {
        ((MainActivity) requireActivity()).open(fragment);
    }

    protected void message(CharSequence text) {
        View v = getView();
        if (v != null) Snackbar.make(v, text, Snackbar.LENGTH_LONG).show();
    }

    /** Callback standard : message d'erreur, sinon message de succès optionnel. */
    protected Callback done(@StringRes int successMessage) {
        return error -> {
            if (!isAdded()) return;
            if (error != null) message(error);
            else if (successMessage != 0) message(getString(successMessage));
        };
    }

    @Nullable
    protected User user() {
        return app.session.user();
    }

    protected RolePolicy.Actor actor() {
        return app.session.actor();
    }

    protected String str(@StringRes int res, Object... args) {
        return getString(res, args);
    }

    protected FeedItem emptyItem(@DrawableRes int icon, @StringRes int title, @StringRes int message) {
        return FeedItem.empty(icon, getString(title), message == 0 ? null : getString(message));
    }

    protected FeedItem section(@StringRes int title) {
        return FeedItem.section(getString(title), null, R.color.primary);
    }
}
