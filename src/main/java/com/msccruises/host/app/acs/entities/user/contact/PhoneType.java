package com.msccruises.host.app.acs.entities.user.contact;

public enum PhoneType {
    MOBILE,
    HOME;

    public static PhoneType from(Integer phoneType) {
        if (phoneType == null)
            return null;

        return switch (phoneType) {
            case 1 -> MOBILE;
            case 2 -> HOME;
            default -> null;
        };
    }
}
