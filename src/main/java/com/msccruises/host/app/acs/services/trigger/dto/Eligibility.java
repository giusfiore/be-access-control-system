package com.msccruises.host.app.acs.services.trigger.dto;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Eligibility {
    private Boolean actual;
    private String message;

    public static Eligibility unknown() {
        return new Eligibility(false, "Cannot communicate with IGA");
    }

    public static Eligibility notEligible() {
        return new Eligibility(false, "The user was not found on IGA");
    }

    public static Eligibility eligible() {
        return new Eligibility(true, "User found on IGA");
    }
}
