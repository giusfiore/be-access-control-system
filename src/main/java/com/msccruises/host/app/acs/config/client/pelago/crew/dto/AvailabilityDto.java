package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityDto {
    @Schema(description = "constraints affecting the availability set")
    private AvailabilityConstraintsDto constraints;

    @Schema(description = "the actual availability set", example = "2021-12-31")
    private LocalDate actual;

    @Schema(description = "true if the user has manually set or confirmed their availability since their last engagement", example = "true")
    private boolean alreadyUpdated;

    @Schema(description = "true if the user has already seen availability", example = "true")
    private boolean alreadySeen;

    private String note;
}
