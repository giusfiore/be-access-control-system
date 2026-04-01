package com.msccruises.host.app.acs.services.resources.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceGroupDto {
    @Schema(description = "This field contains the unique identifier of the resource group",
            example = "a057c977-1dce-471d-be11-02970f3987c6")
    private UUID uiResourceGroup;

    @Schema(description = "This field contains the name of the resource group",
            example = "Dashboard")
    private String name;

    @Getter(AccessLevel.NONE)
    @Schema(description = "This collection contains the related resources")
    private Set<ResourceDto> resources;

    public ResourceGroupDto(UUID uiResourceGroup, String name) {
        this.uiResourceGroup = uiResourceGroup;
        this.name = name;
    }

    public Set<ResourceDto> getResources() {
        if(resources == null)
            resources = new HashSet<>();
        return resources;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof final ResourceGroupDto that)) return false;

        return uiResourceGroup.equals(that.uiResourceGroup);
    }

    @Override
    public int hashCode() {
        return uiResourceGroup.hashCode();
    }
}
