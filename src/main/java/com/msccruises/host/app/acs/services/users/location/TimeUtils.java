package com.msccruises.host.app.acs.services.users.location;

import lombok.experimental.UtilityClass;
import org.springframework.lang.NonNull;

import java.time.LocalDateTime;

@UtilityClass
public class TimeUtils {
    public static boolean isBetween(@NonNull LocalDateTime matcher, @NonNull LocalDateTime start, @NonNull LocalDateTime end) {
        return !matcher.isAfter(end) && !matcher.isBefore(start);
    }
}
