package com.msccruises.host.app.acs.job.util;

import lombok.experimental.UtilityClass;
import org.springframework.batch.core.JobExecution;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.time.LocalDateTime;
import java.util.UUID;

@UtilityClass
public class JobParameterExtractor {
    @NonNull
    public static String getRequiredStringParameter(@NonNull JobExecution jobExecution, @NonNull String parameterName) {
        final var value = jobExecution.getJobParameters().getString(parameterName);
        return getOrThrow("String", parameterName, value);
    }

    @NonNull
    public static int getRequiredIntParameter(@NonNull JobExecution jobExecution, @NonNull String parameterName) {
        final var value = jobExecution.getJobParameters().getLong(parameterName);
        return getOrThrow("Long", parameterName, value).intValue();
    }

    @NonNull
    public static boolean getRequiredBooleanParameter(@NonNull JobExecution jobExecution, @NonNull String parameterName) {
        final var value = jobExecution.getJobParameters().getString(parameterName);
        final var safeValue = getOrThrow("Boolean", parameterName, value);
        try {
            return Boolean.parseBoolean(safeValue);
        } catch (Exception e) {
            throw new InvalidParameterException("Boolean", safeValue);
        }
    }

    @NonNull
    public static UUID getRequiredUUIDParameter(@NonNull JobExecution jobExecution, @NonNull String parameterName) {
        final var value = jobExecution.getJobParameters().getString(parameterName);
        final var safeValue = getOrThrow("UUID", parameterName, value);
        try {
            return UUID.fromString(safeValue);
        } catch (Exception e) {
            throw new InvalidParameterException("UUID", safeValue);
        }
    }

    @NonNull
    public static LocalDateTime getRequiredLocalDateTimeParameter(@NonNull JobExecution jobExecution, @NonNull String parameterName) {
        final var value = jobExecution.getJobParameters().getLocalDateTime(parameterName);
        return getOrThrow("LocalDateTime", parameterName, value);
    }

    @NonNull
    private static <T> T getOrThrow(@NonNull String parameterType, @NonNull String parameterName, @Nullable T value) {
        if (value == null)
            throw new MissingParameterException(parameterType, parameterName);
        else
            return value;
    }
}
