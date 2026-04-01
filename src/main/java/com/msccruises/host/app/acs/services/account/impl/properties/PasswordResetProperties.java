package com.msccruises.host.app.acs.services.account.impl.properties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.lang.NonNull;

import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;

@Getter
@Setter
@NoArgsConstructor
@ConfigurationProperties(prefix = "host-app.password-reset")
public class PasswordResetProperties {

    @NonNull
    private RateLimit genericRateLimit;

    @NonNull
    private WrongBirthDate wrongBirthDate;

    @NonNull
    private RateLimit verificationCode;

    @NonNull
    private IgaBatch igaBatch;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RateLimit {
        @NonNull
        private Integer maxAttempts;

        @NonNull
        private Duration windowSize;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WrongBirthDate {
        @NonNull
        private RateLimit rateLimit;

        @NonNull
        private ExponentialCurve exponentialCurve;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExponentialCurve {
        @NonNull
        private Duration initialDelay;

        @NonNull
        private Duration maxDelay;

        @NonNull
        private Double growthFactor;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IgaBatch {

        @NonNull
        private LocalTime start;

        @NonNull
        private Duration duration;

        @NonNull
        private ZoneId timezone;
    }
}
