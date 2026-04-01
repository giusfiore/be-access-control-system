package com.msccruises.host.app.acs.services.organization.dto;

import com.msccruises.host.app.acs.config.mongo.UuidIdentified;
import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationDto implements UuidIdentified {
    @Schema(description = "Name of the organization", example = "MSC Cruises")
    private String name;

    @Schema(description = "Unique identifier of the organization item", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID uiItem;

    @Schema(description = "Visibility status of the organization", example = "true")
    private Boolean isVisible;

    @Schema(description = "Indicates if the organization is a leaf node", example = "false")
    private Boolean isLeaf;

    @Schema(description = "Level of the organization in the hierarchy", example = "DEPARTMENT")
    private OrganizationLevel organizationLevel;

    @Schema(description = "Children of the current organization node")
    private Set<OrganizationDto> children;

    @Override
    public UUID getId() {
        return getUiItem();
    }
}
