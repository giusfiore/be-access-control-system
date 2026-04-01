package com.msccruises.host.app.acs.services.groups.dto;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrganizationScopeDto {
    @Schema(description = "Name of the organization scope", example = "Food & Beverage")
    private String name;

    @Schema(description = "Level of the organization", example = "DEPARTMENT")
    private OrganizationLevel organizationLevel;

    @Schema(description = "Unique identifier of the item", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID uiItem;
}
