package com.dzleague.app;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.dzleague.app.notifications.NotificationHelper;
import com.dzleague.app.ui.calendar.CalendarFragment;
import com.dzleague.app.ui.favorites.FavoritesFragment;
import com.dzleague.app.ui.home.HomeFragment;
import com.dzleague.app.ui.leagues.LeaguesFragment;
import com.dzleague.app.ui.match.MatchFragment;
import com.dzleague.app.ui.notifications.NotificationsFragment;
import com.dzleague.app.ui.profile.ProfileFragment;
import com.dzleague.app.ui.search.SearchFragment;
import com.dzleague.app.util.UiUtils;

/** Activité unique : en-tête, navigation inférieure et pile de fragments. */
public class MainActivity extends AppCompatActivity {

    public static final int TAB_HOME = 0;
    public static final int TAB_LEAGUES = 1;
    public static final int TAB_CALENDAR = 2;
    public static final int TAB_FAVORITES = 3;
    public static final int TAB_PROFILE = 4;

    private static final String STATE_TAB = "tab";
    private static final String PREF_ASKED_NOTIF = "asked_notification_permission";

    private View[] tabs;
    private int currentTab = TAB_HOME;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        AppContainer app = AppContainer.get(this);
        UiUtils.pulse(findViewById(R.id.dotLogo));
        UiUtils.pulse(findViewById(R.id.dotLivePill));

        View pill = findViewById(R.id.pillLive);
        TextView liveCount = findViewById(R.id.tvLiveCount);
        app.matches.liveCount().observe(this, count -> {
            int n = count == null ? 0 : count;
            liveCount.setText(getString(R.string.live_count, n));
            pill.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        });
        TextView badge = findViewById(R.id.tvNotifBadge);
        app.notifications.unreadCount().observe(this, count -> {
            int n = count == null ? 0 : count;
            badge.setText(n > 9 ? "9+" : String.valueOf(n));
            badge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        });
        findViewById(R.id.btnSearch).setOnClickListener(v -> open(new SearchFragment()));
        findViewById(R.id.btnNotifications).setOnClickListener(v -> open(new NotificationsFragment()));

        tabs = new View[]{findViewById(R.id.navHome), findViewById(R.id.navLeagues), findViewById(R.id.navCalendar),
                findViewById(R.id.navFavorites), findViewById(R.id.navSettings)};
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(v -> selectTab(index));
        }

        if (savedInstanceState == null) {
            selectTab(TAB_HOME);
            handleIntent(getIntent());
            askNotificationPermissionOnce();
        } else {
            currentTab = savedInstanceState.getInt(STATE_TAB, TAB_HOME);
            highlightTab(currentTab);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, currentTab);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    /** Ouverture depuis une notification : détail du match concerné. */
    private void handleIntent(Intent intent) {
        long matchId = intent == null ? 0 : intent.getLongExtra(NotificationHelper.EXTRA_MATCH_ID, 0);
        if (matchId != 0) open(MatchFragment.newInstance(matchId));
    }

    private void askNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < 33 || NotificationHelper.canPost(this)) return;
        SharedPreferences prefs = getSharedPreferences("ui", Context.MODE_PRIVATE);
        if (prefs.getBoolean(PREF_ASKED_NOTIF, false)) return;
        prefs.edit().putBoolean(PREF_ASKED_NOTIF, true).apply();
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    public void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canPost(this)) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    /** Affiche un onglet : vide la pile de navigation puis affiche l'écran racine. */
    public void selectTab(int index) {
        currentTab = index;
        highlightTab(index);
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        Fragment root;
        switch (index) {
            case TAB_LEAGUES: root = new LeaguesFragment(); break;
            case TAB_CALENDAR: root = new CalendarFragment(); break;
            case TAB_FAVORITES: root = new FavoritesFragment(); break;
            case TAB_PROFILE: root = new ProfileFragment(); break;
            default: root = new HomeFragment(); break;
        }
        fm.beginTransaction().replace(R.id.fragmentContainer, root).commit();
    }

    private void highlightTab(int index) {
        for (int i = 0; i < tabs.length; i++) tabs[i].setSelected(i == index);
    }

    /** Ouvre un écran de détail par-dessus l'écran courant (retour possible). */
    public void open(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out,
                        android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();
    }
}
