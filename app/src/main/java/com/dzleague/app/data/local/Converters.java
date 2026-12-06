package com.dzleague.app.data.local;

import androidx.room.TypeConverter;

import com.dzleague.app.model.CompetitionFormat;
import com.dzleague.app.model.EventType;
import com.dzleague.app.model.FavoriteType;
import com.dzleague.app.model.MatchStatus;
import com.dzleague.app.model.NotificationType;
import com.dzleague.app.model.Position;
import com.dzleague.app.model.RegistrationStatus;
import com.dzleague.app.model.Role;
import com.dzleague.app.model.SanctionType;
import com.dzleague.app.model.TiebreakRule;

/** Les énumérations sont stockées par leur nom (lisible et stable). */
public final class Converters {

    private Converters() {}

    private static <E extends Enum<E>> E parse(Class<E> type, String value) {
        if (value == null) return null;
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @TypeConverter public static String fromStatus(MatchStatus v) { return v == null ? null : v.name(); }
    @TypeConverter public static MatchStatus toStatus(String v) { return parse(MatchStatus.class, v); }

    @TypeConverter public static String fromFormat(CompetitionFormat v) { return v == null ? null : v.name(); }
    @TypeConverter public static CompetitionFormat toFormat(String v) { return parse(CompetitionFormat.class, v); }

    @TypeConverter public static String fromEventType(EventType v) { return v == null ? null : v.name(); }
    @TypeConverter public static EventType toEventType(String v) { return parse(EventType.class, v); }

    @TypeConverter public static String fromFavoriteType(FavoriteType v) { return v == null ? null : v.name(); }
    @TypeConverter public static FavoriteType toFavoriteType(String v) { return parse(FavoriteType.class, v); }

    @TypeConverter public static String fromNotificationType(NotificationType v) { return v == null ? null : v.name(); }
    @TypeConverter public static NotificationType toNotificationType(String v) { return parse(NotificationType.class, v); }

    @TypeConverter public static String fromPosition(Position v) { return v == null ? null : v.name(); }
    @TypeConverter public static Position toPosition(String v) { return parse(Position.class, v); }

    @TypeConverter public static String fromRegistrationStatus(RegistrationStatus v) { return v == null ? null : v.name(); }
    @TypeConverter public static RegistrationStatus toRegistrationStatus(String v) { return parse(RegistrationStatus.class, v); }

    @TypeConverter public static String fromRole(Role v) { return v == null ? null : v.name(); }
    @TypeConverter public static Role toRole(String v) { return parse(Role.class, v); }

    @TypeConverter public static String fromSanctionType(SanctionType v) { return v == null ? null : v.name(); }
    @TypeConverter public static SanctionType toSanctionType(String v) { return parse(SanctionType.class, v); }

    @TypeConverter public static String fromTiebreak(TiebreakRule v) { return v == null ? null : v.name(); }
    @TypeConverter public static TiebreakRule toTiebreak(String v) { return parse(TiebreakRule.class, v); }
}
