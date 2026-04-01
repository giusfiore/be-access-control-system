package com.msccruises.host.app.acs.services.groups;

import com.msccruises.host.app.acs.entities.groups.Group;
import com.msccruises.host.app.acs.services.groups.dto.OrganizationScopeDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class GroupTuple {
    private Group group;

    private List<ScopeDto> scopesDto;
    private OrganizationScopeDto organizationScopeDto;
    private Collection<ResourceGroupDto> resourceGroupsDto;

    public GroupTuple(Group group, List<ScopeDto> scopesDto) {
        this.group = group;
        this.scopesDto = scopesDto;
    }

    public GroupTuple add(OrganizationScopeDto organizationScopeDto) {
        this.organizationScopeDto = organizationScopeDto;
        return this;
    }

    public GroupTuple add(Collection<ResourceGroupDto> resourceGroupsDto) {
        this.resourceGroupsDto = resourceGroupsDto;
        return this;
    }
}
