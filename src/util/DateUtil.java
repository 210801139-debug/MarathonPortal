package util;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DateUtil {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() {
    }

    public static String format(LocalDateTime value) {
        return value == null ? "n/a" : DATE_TIME.format(value);
    }

    public static String format(LocalDate value) {
        return value == null ? "n/a" : DATE.format(value);
    }

    public static long hoursUntil(LocalDateTime future) {
        return Duration.between(LocalDateTime.now(), future).toHours();
    }

    public static long daysAgo(LocalDateTime past) {
        return Duration.between(past, LocalDateTime.now()).toDays();
    }

    public static String recency(LocalDateTime timestamp) {
        long days = Math.max(0, daysAgo(timestamp));
        if (days == 0) {
            return "today";
        }
        if (days == 1) {
            return "1 day ago";
        }
        return days + " days ago";
    }

    public static boolean isOlderThanMonths(LocalDateTime timestamp, int months) {
        return timestamp.isBefore(LocalDateTime.now().minusMonths(months));
    }

    public static boolean isOlderThanDays(LocalDateTime timestamp, int days) {
        return timestamp.isBefore(LocalDateTime.now().minusDays(days));
    }
}