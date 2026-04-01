package com.msccruises.host.app.acs.services.users.dto.grant;

import com.msccruises.host.app.acs.entities.scope.ScopeType;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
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
public class ScopedResourceDto extends ScopeDto {
    @Schema(description = "This collection contains the resource group of this scope")
    private Set<ResourceGroupDto> resourceGroups;

    public ScopedResourceDto(UUID id,
                             UUID uiBusinessUnit,
                             String name,
                             ScopeType type,
                             UUID uiImage,
                             Boolean selfShip,
                             Set<ResourceGroupDto> resourceGroups) {
        super(id, uiBusinessUnit, name, type, uiImage, selfShip);
        this.resourceGroups = resourceGroups;
    }

    public Set<ResourceGroupDto> getResourceGroups() {
        if (resourceGroups == null)
            resourceGroups = new HashSet<>();
        return resourceGroups;
    }
}
