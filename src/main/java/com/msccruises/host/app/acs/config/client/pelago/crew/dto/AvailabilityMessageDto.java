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
public class AvailabilityMessageDto {
    @Schema(description = "the type of the message", example = "OK")
    private AvailabilityMessageType type;

    @Schema(description = "The title of the message", example = "Title")
    private String title;

    @Schema(description = "the message to show to the user", example = "ok message")
    private String message;

    @Schema(description = "the unique code of the message", example = "T01", nullable = true)
    private String code;
}
