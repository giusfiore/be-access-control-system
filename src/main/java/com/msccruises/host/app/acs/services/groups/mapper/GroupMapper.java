package com.msccruises.host.app.acs.services.groups.mapper;

import com.msccruises.host.app.acs.entities.groups.Group;
import com.msccruises.host.app.acs.entities.groups.ResourceGrant;
import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.services.groups.dto.GroupDto;
import com.msccruises.host.app.acs.services.groups.dto.GroupIdentityDto;
import com.msccruises.host.app.acs.services.groups.dto.OrganizationScopeDto;
import com.msccruises.host.app.acs.services.groups.rto.GroupRto;
import com.msccruises.host.app.acs.services.groups.rto.ResourceGrantRto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mapstruct.NullValuePropertyMappingStrategy.IGNORE;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    @Mapping(target = "id", source = "group.id")
    @Mapping(target = "uiBusinessUnit", source = "group.uiBusinessUnit")
    @Mapping(target = "name", source = "group.name")
    GroupIdentityDto toIdentityDto(Group group);

    @Mapping(target = "id", source = "group.id")
    @Mapping(target = "uiBusinessUnit", source = "group.uiBusinessUnit")
    @Mapping(target = "name", source = "group.name")
    @Mapping(target = "description", source = "group.description")
    @Mapping(target = "uiUsersImage", source = "members", qualifiedByName = "toUserIds")
    @Mapping(target = "grants", source = "resourceGroups")
    @Mapping(target = "organizationScope", source = "organizationScopeDto")
    @Mapping(target = "scopes", source = "scopes")
    @Mapping(target = "grantOnSelfShipScope", source = "group.grantOnSelfShipScope")
    @Mapping(target = "grantOnAllScope", source = "group.grantOnAllScope")
    GroupDto toDto(Group group,
                   Collection<Member> members,
                   Collection<ScopeDto> scopes,
                   OrganizationScopeDto organizationScopeDto,
                   Collection<ResourceGroupDto> resourceGroups);

    @Named("toUserIds")
    default Set<UUID> toUserIds(Collection<Member> members) {
        if (members == null) {
            return Set.of();
        }
        return members.stream()
                .map(Member::getUserId)
                .collect(Collectors.toSet());
    }

    @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
    @Mapping(target = "deleted", expression = ("java(false)"))
    @Mapping(target = "admin", expression = ("java(false)"))
    @Mapping(target = "host", expression = ("java(false)"))
    Group toEntity(GroupRto groupRto, UUID uiBusinessUnit);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "admin", ignore = true)
    @Mapping(target = "host", ignore = true)
    @Mapping(target = "uiBusinessUnit", ignore = true)
    @Mapping(target = "name", nullValuePropertyMappingStrategy = IGNORE)
    @Mapping(target = "description", source = "description", nullValuePropertyMappingStrategy = IGNORE)
    @Mapping(target = "sourceTemplate", source = "sourceTemplate", nullValuePropertyMappingStrategy = IGNORE)
    @Mapping(target = "scopes", expression = "java(updateUis(group.getScopes(), groupRto.getScopes()))")
    @Mapping(target = "resourceGrants", expression = "java(updateResourceGrants(group.getResourceGrants(), groupRto.getResourceGrants()))")
    @Mapping(target = "organizationScope", nullValuePropertyMappingStrategy = IGNORE)
    @Mapping(target = "grantOnSelfShipScope", nullValuePropertyMappingStrategy = IGNORE)
    @Mapping(target = "grantOnAllScope", nullValuePropertyMappingStrategy = IGNORE)
    @Mapping(target = "deleted", source = "deleted", nullValuePropertyMappingStrategy = IGNORE)
    void patchEntity(@MappingTarget Group group, GroupRto groupRto);

    default Set<UUID> updateUis(Set<UUID> target, Set<UUID> source) {
        if (source == null)
            return target;
        else
            return source;
    }

    default Set<ResourceGrant> updateResourceGrants(Set<ResourceGrant> target, List<ResourceGrantRto> source) {
        if (source == null)
            return target;

        return source.stream()
                .map(this::toEntity)
                .collect(Collectors.toSet());
    }

    ResourceGrant toEntity(ResourceGrantRto resourceGrantRto);
}