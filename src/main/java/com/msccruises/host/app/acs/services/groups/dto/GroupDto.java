package com.msccruises.host.app.acs.services.groups.dto;

import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GroupDto extends GroupIdentityDto {
    @Schema(description = "Description of the group", example = "This is the admin group")
    private String description;

    @Schema(description = "The information about the template used")
    private String sourceTemplate;

    @Schema(description = "Set of resource grants associated with the group")
    private Set<ResourceGroupDto> grants;

    @Schema(description = "Organization scope associated with the group")
    private OrganizationScopeDto organizationScope;

    @Schema(description = "Set of scope identifiers associated with the group")
    private Set<ScopeDto> scopes;

    @Schema(description = "Indicates if the group has grant on self-ship scope", example = "true")
    private boolean grantOnSelfShipScope;

    @Schema(description = "Indicates if the group has grant on all scope", example = "false")
    private boolean grantOnAllScope;

    @Schema(description = "Indicates if the group is deleted or not", example = "false")
    private boolean deleted;

    @Schema(description = "Set of entity identifiers associated with the group image",
            example = "[\"123e4567-e89b-12d3-a456-426614174002\", \"123e4567-e89b-12d3-a456-426614174003\"]")
    private Set<UUID> uiUsersImage;
}
