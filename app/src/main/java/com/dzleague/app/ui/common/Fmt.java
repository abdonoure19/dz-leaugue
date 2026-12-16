package com.dzleague.app.ui.common;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Formats de date en français. */
public final class Fmt {
    private static final Locale FR = Locale.FRANCE;

    private Fmt() {}

    public static String time(long millis) {
        return new SimpleDateFormat("HH:mm", FR).format(new Date(millis));
    }

    public static String day(long millis) {
        return new SimpleDateFormat("d MMM", FR).format(new Date(millis));
    }

    public static String date(long millis) {
        return new SimpleDateFormat("d MMM yyyy", FR).format(new Date(millis));
    }

    /** Vrai si l'heure est connue (00:00 = heure non renseignée dans la source). */
    public static boolean hasTime(long millis) {
        return millis != startOfDay(millis);
    }

    public static String dayTime(long millis) {
        return new SimpleDateFormat("EEE d MMM • HH:mm", FR).format(new Date(millis));
    }

    public static String weekday(long millis) {
        String s = new SimpleDateFormat("EEEE", FR).format(new Date(millis));
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static String longDay(long millis) {
        String s = new SimpleDateFormat("EEEE d MMMM yyyy", FR).format(new Date(millis));
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static String dateTimeInput(long millis) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", FR).format(new Date(millis));
    }

    /** Début de journée locale. */
    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long addDays(long dayStart, int days) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dayStart);
        c.add(Calendar.DAY_OF_MONTH, days);
        return c.getTimeInMillis();
    }

    public static boolean sameDay(long a, long b) {
        return startOfDay(a) == startOfDay(b);
    }
}
