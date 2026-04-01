package com.msccruises.host.app.acs.services.users.location.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LocationType {
    BOARDING(true, false),
    AT_PORT(true, true),
    AT_SEA(true, true),
    AT_HOME(false, false),
    UNKNOWN(false, false);

    private final boolean shipReady;
    private final boolean shipBoardAccountReady;

    @JsonCreator
    public LocationType jsonCreator(String value) {
        for (LocationType locationType : LocationType.values()) {
            if (locationType.name().equalsIgnoreCase(value))
                return locationType;
        }

        throw new IllegalArgumentException("Invalid LocationType value: " + value);
    }
}
