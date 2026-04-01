package com.msccruises.host.app.acs.services.users.location.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.geo.Point;

import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserLocationInfo {
    @Schema(description = "Enum that describes the entity location", example = "AT_PORT")
    private LocationType location;

    @Schema(description = "UUID of the ship", example = "bc8c57a6-db87-4441-b27a-497ae3ad4e29")
    private UUID uiShip;

    @Schema(description = "The name of the ship", example = "MSC Bellissima")
    private String shipName;
    @Schema(description = "UUID of the port", example = "284df972-9764-439f-9507-f57237fe7682")
    private UUID uiPort;
    @Schema(description = "The name of the port", example = "Barcelona")
    private String portName;
    @Schema(description = "The code of the port", example = "TRGEM")
    private String portCode;
    @Schema(description = "The name of the country", example = "Spain")
    private String countryName;
    @Schema(description = "The Point location of the ship, expressed in latitude and longitude")
    private Point portCoordinates;

    @Schema(description = "The telephone number of the emergency service", example = "+39 333 365365363")
    private String emergencyNumber;

    @Schema(description = "The temporal duration of the cached information", example = "PT8H10M44.9056071S")
    private Duration expire;

    @Schema(description = "The date of the estimated next embark", example = "2023-02-23")
    private LocalDate estimatedEmbarkDate;
    @Schema(description = "The date of the estimated next disembark", example = "2023-06-21")
    private LocalDate estimatedDisembarkDate;

    @Schema(description = "The port agency address")
    private AddressInfo portAgency;

    public static UserLocationInfo unknown() {
        final var userLocationInfo = new UserLocationInfo();

        userLocationInfo.setLocation(LocationType.UNKNOWN);

        return userLocationInfo;
    }

    public static UserLocationInfo atHome(String number) {
        final var userLocationInfo = new UserLocationInfo();

        userLocationInfo.setLocation(LocationType.AT_HOME);
        userLocationInfo.setEmergencyNumber(number);
        userLocationInfo.setExpire(Duration.ofHours(6));

        return userLocationInfo;
    }
}
