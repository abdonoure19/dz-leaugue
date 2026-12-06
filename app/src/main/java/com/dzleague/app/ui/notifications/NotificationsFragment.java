package com.dzleague.app.ui.notifications;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.dzleague.app.R;
import com.dzleague.app.model.AppNotification;
import com.dzleague.app.ui.common.FeedFragment;
import com.dzleague.app.ui.common.FeedItem;
import com.dzleague.app.ui.common.Fmt;
import com.dzleague.app.ui.common.FormDialog;
import com.dzleague.app.ui.match.MatchFragment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Centre de notifications locales. */
public class NotificationsFragment extends FeedFragment {

    private LiveData<List<AppNotification>> notifications;

    @Override
    protected void onReady(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setTitle(R.string.notifications);
        setSubtitle(getString(R.string.notifications_subtitle));
        notifications = app.notifications.all();
        observe(notifications);
        setMenu(Arrays.asList(
                new MenuAction(getString(R.string.mark_all_read), () -> app.notifications.markAllRead()),
                new MenuAction(getString(R.string.clear_all), () -> FormDialog.confirm(requireContext(),
                        getString(R.string.clear_all), getString(R.string.clear_all_msg), () -> app.notifications.clear()))));
    }

    @Override
    public void onPause() {
        super.onPause();
        if (app != null) app.notifications.markAllRead();
    }

    @Override
    protected List<FeedItem> build() {
        List<FeedItem> items = new ArrayList<>();
        items.add(FeedItem.banner(getString(R.string.notifications_local_note)));
        List<AppNotification> list = notifications.getValue();
        if (list == null || list.isEmpty()) {
            items.add(emptyItem(R.drawable.ic_notifications, R.string.notifications_empty, R.string.notifications_empty_hint));
            return items;
        }
        for (AppNotification n : list) {
            FeedItem row = FeedItem.row(n.title, n.body);
            row.icon = R.drawable.ic_notifications;
            row.accent = n.read ? R.color.on_surface_variant : R.color.primary;
            row.badge = Fmt.day(n.createdAt) + " " + Fmt.time(n.createdAt);
            row.highlighted = !n.read;
            if (n.matchId != null) {
                long id = n.matchId;
                row.onClick = () -> open(MatchFragment.newInstance(id));
            }
            items.add(row);
        }
        return items;
    }
}
