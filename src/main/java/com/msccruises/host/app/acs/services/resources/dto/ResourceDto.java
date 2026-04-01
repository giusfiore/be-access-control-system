package com.msccruises.host.app.acs.services.resources.dto;

import com.msccruises.host.app.acs.entities.resource.ResourceType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDto {
    @Schema(description = "This field contains the unique identifier of the resource",
            example = "a057c977-1dce-471d-be11-02970f3987c6")
    private UUID uiResource;

    @Schema(description = "This field contains the name of the resource",
            example = "Total entity")
    private String name;

    @Schema(description = "The type of the resource",
            example = "KPI")
    private ResourceType type;

    @Schema(description = "This field contains the grants of the users for this resource",
            example = "[\"view\", \"edit\", \"delete\"]")
    private Set<String> grants;

    public ResourceDto(UUID uiResource, String name, ResourceType type) {
        this.uiResource = uiResource;
        this.name = name;
        this.type = type;
    }

    public Set<String> getGrants() {
        if (grants == null)
            grants = new HashSet<>();

        return grants;
    }
}
