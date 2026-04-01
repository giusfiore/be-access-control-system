package com.msccruises.host.app.acs.entities.org;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
@AllArgsConstructor
public enum OrganizationLevel {
    BUSINESS_UNIT(0),
    DIVISION(1),
    SUB_DIVISION(2),
    DEPARTMENT(3),
    SUB_DEPARTMENT(4),
    JOB(5);

    private final int depthLevel;

    public static OrganizationLevel fromString(String value) {
        if (!StringUtils.hasText(value))
            throw new IllegalArgumentException("Invalid null value for OrganizationLevel");

        return switch (value.toUpperCase()) {
            case "BUSINESS_UNIT" -> BUSINESS_UNIT;
            case "DIVISION" -> DIVISION;
            case "SUB_DIVISION" -> SUB_DIVISION;
            case "DEPARTMENT" -> DEPARTMENT;
            case "SUB_DEPARTMENT" -> SUB_DEPARTMENT;
            case "JOB" -> JOB;
            default -> throw new IllegalArgumentException("Invalid value: " + value);
        };
    }
}
