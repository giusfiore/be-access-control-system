package com.msccruises.host.app.acs.entities.org;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Frontline {
    FRONT_OF_THE_HOUSE("F", "Front of the House"),
    HEARTH_OF_THE_HOUSE("B", "Heart of the House");

    private final String key;
    private final String description;

    public static Frontline fromKey(String key) {
        for (Frontline frontline : Frontline.values()) {
            if (frontline.getKey().equals(key)) {
                return frontline;
            }
        }
        return null;
    }
}
