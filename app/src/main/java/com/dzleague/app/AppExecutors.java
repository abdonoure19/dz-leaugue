package com.dzleague.app;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Un thread disque séquentiel (écritures cohérentes) + le thread principal. */
public final class AppExecutors {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    public void io(Runnable r) {
        io.execute(r);
    }

    public void main(Runnable r) {
        main.post(r);
    }
}
