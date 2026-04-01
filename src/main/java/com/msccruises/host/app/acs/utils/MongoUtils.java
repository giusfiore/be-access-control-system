package com.msccruises.host.app.acs.utils;

import lombok.experimental.UtilityClass;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

@UtilityClass
public class MongoUtils {
    public static String formatStringForRegex(@Nullable String input) {
        if (!StringUtils.hasText(input))
            return null;

        return ".*" + input.replaceAll("[^a-zA-Z0-9@._-]", ".*") + ".*";
    }

}
