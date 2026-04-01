package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityConstraintsDto {
    @Schema(description = "true if the availability can be updated", example = "true")
    private boolean editable;

    @Schema(description = "the message to show to the user")
    private List<AvailabilityMessageDto> messages;

    @Schema(description = "the lower bound of the availability set", example = "2021-12-31")
    private LocalDate lowerBound;

    @Schema(description = "the upper bound of the availability set", example = "2021-12-31")
    private LocalDate upperBound;
}
