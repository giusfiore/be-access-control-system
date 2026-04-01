package com.msccruises.host.app.acs.utils;

import lombok.experimental.UtilityClass;

import java.time.*;

@UtilityClass
public class TimeUtils {
    public static Instant toInstantAtStartOfDay(LocalDate date) {
        if (date == null)
            return null;

        return date.atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    public static Instant toInstantAtEndOfDay(LocalDate date) {
        if (date == null)
            return null;

        return date.atStartOfDay().plusDays(1).minusNanos(1).toInstant(ZoneOffset.UTC);
    }

    public static Instant toInstant(LocalDateTime dateTime) {
        if (dateTime == null)
            return null;

        return dateTime.toInstant(ZoneOffset.UTC);
    }

    public static String toString(Duration duration){
        long totalSeconds = duration.getSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        StringBuilder message = new StringBuilder();

        if (hours > 0)
            message.append(hours)
                    .append("h, ");

        if (minutes > 0)
            message.append(minutes)
                    .append("m, ");

        if (seconds > 0)
            message.append(seconds)
                    .append("s, ");

        if (message.isEmpty())
            message.append("0 seconds, ");

        message.delete(
                message.length() - 2,
                message.length());

        return message.toString();
    }
}
