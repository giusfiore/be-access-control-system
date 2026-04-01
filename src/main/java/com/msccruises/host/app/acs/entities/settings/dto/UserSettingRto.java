package com.msccruises.host.app.acs.entities.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserSettingRto {
    @Schema(description = "This field must contain the value of the user setting",
            example = "User Setting Value")
    @NotNull
    private String value;

    @Schema(description = "This field must contain the key of the user setting",
            example = "User Setting Key")
    @NotNull
    private String key;
}