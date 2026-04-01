package com.msccruises.host.app.acs.services.trigger.dto;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class IdpStatus {
    private String status;
    private String message;

    public static IdpStatus notActive() {
        return new IdpStatus("NOT_ACTIVE", "The user is currently disabled on Entra.");
    }

    public static IdpStatus active() {
        return new IdpStatus("ACTIVE", "Password reset is available.");
    }

    public static IdpStatus suspended() {
        return new IdpStatus("SUSPENDED", "Password reset is required.");
    }

    public static IdpStatus notPresent() {
        return new IdpStatus("NOT_PRESENT", "The user is not mapped on our side. Please refresh and try again.");
    }
}