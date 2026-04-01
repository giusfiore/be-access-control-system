package com.msccruises.host.app.acs.services.scopes.dto;

import com.msccruises.host.app.acs.config.mongo.UuidIdentified;
import com.msccruises.host.app.acs.entities.scope.ScopeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScopeDto implements UuidIdentified {
    @Schema(description = "The id of the scope", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "The id of the business unit", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID uiBusinessUnit;

    @Schema(description = "The name of the scope", example = "Explora I")
    private String name;

    @Schema(description = "The type of the scope", example = "SHIP")
    private ScopeType type;

    @Schema(description = "The image of the scope", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID uiImage;

    @Schema(description = "State if this scope is the self ship scope for thi user", example = "true")
    private Boolean selfShip;
}
