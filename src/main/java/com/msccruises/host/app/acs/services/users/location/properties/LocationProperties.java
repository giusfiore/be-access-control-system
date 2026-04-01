package com.msccruises.host.app.acs.services.users.location.properties;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.time.Period;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@ConfigurationProperties(prefix = "host-app.location")
public class LocationProperties {
    @NotNull
    private EventOffset boarding;

    @NotNull
    private EventOffset landing;

    private List<EmergencyNumber> emergencyNumbers;

    private Duration defaultCacheDuration = Duration.ofMinutes(30);

    @Getter
    @Setter
    @NoArgsConstructor
    public static class EventOffset {
        @NotNull
        private Period lower;

        @NotNull
        private Period upper;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class EmergencyNumber {
        private UUID uiBusinessUnit;
        private String number;
    }
}
