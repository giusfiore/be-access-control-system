package com.msccruises.host.app.acs.services.groups.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class GroupIdentityDto {
    @Schema(description = "Unique identifier of the group", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Unique identifier of the business unit", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID uiBusinessUnit;

    @Schema(description = "Name of the group", example = "Admin Group")
    private String name;
}
