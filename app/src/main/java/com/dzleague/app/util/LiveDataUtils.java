package com.dzleague.app.util;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Observer;

/** switchMap sans ambiguïté de surcharge Java/Kotlin (lifecycle 2.6+). */
public final class LiveDataUtils {

    public interface Fn<X, Y> {
        Y apply(X x);
    }

    private LiveDataUtils() {}

    public static <X, Y> LiveData<Y> switchMap(LiveData<X> source, Fn<X, LiveData<Y>> fn) {
        MediatorLiveData<Y> result = new MediatorLiveData<>();
        result.addSource(source, new Observer<X>() {
            private LiveData<Y> current;

            @Override
            public void onChanged(X value) {
                LiveData<Y> next = fn.apply(value);
                if (current == next) return;
                if (current != null) result.removeSource(current);
                current = next;
                if (current != null) result.addSource(current, result::setValue);
            }
        });
        return result;
    }
}
