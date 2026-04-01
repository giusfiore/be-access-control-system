package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySetDto {
    @Schema(description = "true if the request is successfully completed", example = "true")
    private boolean success;

    @Schema(description = "Provide Optional Information that should be shown to the user")
    private AvailabilityMessageDto information;
}
