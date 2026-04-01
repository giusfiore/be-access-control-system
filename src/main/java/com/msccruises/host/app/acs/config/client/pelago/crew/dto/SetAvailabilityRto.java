package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class SetAvailabilityRto {
    @NotNull
    @Schema(description = "the date of the availability", example = "2021-12-31")
    private LocalDate date;

    @Length(max = 255)
    @Schema(description = "a note about the availability", example = "I will be on vacation")
    private String note;
}
