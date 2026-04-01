package com.msccruises.host.app.acs.utils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UtilityClass
public class LoggingUtils {
    public static void logRetrievingAsset(String messagePrefix) {
        log.info("### Retrieving asset for {}", messagePrefix);
    }

    public static void logAssetRetrieved(String messagePrefix, Integer quantity) {
        log.info("### Retrieved {} asset for {}", quantity, messagePrefix);
    }

    public static void logFirstStage(String messagePrefix) {
        log.info("### Starting {} -> Progress: 0%", messagePrefix);
    }

    public static void logStage(String messagePrefix, int current, int total) {
        logStage(messagePrefix, current, total, 20);
    }

    public static void logStage(String messagePrefix, int current, int total, int progressions) {
        if (progressions < 1)
            progressions = 20;

        final var progressInterval = total < progressions
                ? 1
                : total / progressions;

        if (current % progressInterval != 0)
            return;

        final var percentage = (current * 100) / total;
        log.info("### {} -> Progress: {}%", messagePrefix, percentage);
    }

    public static void logLastStage(String messagePrefix) {
        log.info("### DONE {}", messagePrefix);
    }
}
