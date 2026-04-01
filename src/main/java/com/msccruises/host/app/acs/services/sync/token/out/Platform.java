package com.msccruises.host.app.acs.services.sync.token.out;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Platform {
    IOS,
    ANDROID,
    HUAWEI;

    @JsonCreator
    public static Platform fromString(String value) {
        for (final var platform : Platform.values())
            if (platform.name().equalsIgnoreCase(value))
                return platform;

        throw new IllegalArgumentException("Valore non riconosciuto per Platform: " + value);
    }
}
