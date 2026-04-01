package com.msccruises.host.app.acs.services.users.impl;

import com.msccruises.host.app.acs.entities.groups.Group;
import com.msccruises.host.app.acs.entities.groups.GroupRepository;
import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.member.MemberRepository;
import com.msccruises.host.app.acs.entities.scope.Scope;
import com.msccruises.host.app.acs.entities.scope.ScopeRepository;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.resource.ResourceInfo;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.resource.ResourceResolver;
import com.msccruises.host.app.acs.services.resources.dto.ResourceDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.users.UserSelfGrantsService;
import com.msccruises.host.app.acs.services.users.dto.grant.ScopedResourceDto;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class DefaultUserSelfGrantsService implements UserSelfGrantsService {
    private final ResourceResolver resourceResolver;
    private final GroupRepository groupRepository;
    private final ScopeRepository scopeRepository;
    private final MemberRepository memberRepository;

    private static ResourceDto getResource(ResourceGroupDto resourceGroup, ResourceInfo resourceInfo) {
        return resourceGroup
                .getResources()
                .stream()
                .filter(res -> res.getUiResource().equals(resourceInfo.uiResource()))
                .findFirst()
                .orElse(new ResourceDto(resourceInfo.uiResource(), resourceInfo.resourceName(), resourceInfo.type()));
    }

    private static ResourceGroupDto getResourceGroup(Set<ResourceGroupDto> resourceGroups, ResourceInfo resourceInfo) {
        return resourceGroups
                .stream()
                .filter(rg -> rg.getUiResourceGroup().equals(resourceInfo.uiResourceGroup()))
                .findFirst()
                .orElse(new ResourceGroupDto(resourceInfo.uiResourceGroup(), resourceInfo.resourceGroupName()));
    }

    @Override
    public Collection<ScopedResourceDto> getGrants() {
        final var uiBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        final var scopes = scopeRepository
                .findAllByUiBusinessUnit(uiBusinessUnit)
                .stream()
                .map(scope -> Map.entry(scope.getId(), scope))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        final var selfShip = getSelfShip();
        final var groups = getMergedGroup(scopes, selfShip);

        if (groups.isEmpty())
            return List.of();

        final var result = initializeMap(scopes, selfShip, groups);

        for (final var group : groups) {

            for (final var scopeId : group.getScopes()) {
                final var scopedResourceDto = result.get(scopeId);
                final var resourceGroups = scopedResourceDto.getResourceGroups();

                for (final var resourceGrant : group.getResourceGrants()) {
                    final var resourceInfo = resourceResolver.resolve(resourceGrant.getUiResource());
                    if (resourceInfo == null)
                        continue;

                    final var resourceGroup = getResourceGroup(resourceGroups, resourceInfo);
                    final var resource = getResource(resourceGroup, resourceInfo);

                    if (!resourceGrant.getGrants().isEmpty()) {
                        resource.getGrants().addAll(resourceGrant.getGrants());
                        resourceGroup.getResources().add(resource);
                        resourceGroups.add(resourceGroup);
                    }
                }
            }
        }

        return result.values()
                .stream()
                .sorted(Comparator.comparing(ScopedResourceDto::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }



    private UUID getSelfShip() {
        final var principalType = AuthenticatedUserInfo.getPrincipalType();
        if (!PrincipalType.HOST.equals(principalType))
            return null;

        final var actualEngagement = AuthenticatedUserInfo
                .getHostPrincipal()
                .getActualEngagement();

        if (actualEngagement == null)
            return null;

        final var now = LocalDate.now();
        final var checkIn = actualEngagement.getCheckIn();
        final var checkOut = actualEngagement.getCheckOut();

        if (checkIn.isAfter(now) || checkOut.isBefore(now))
            return null;

        return actualEngagement.getUiShip();
    }

    private List<Group> getMergedGroup(Map<UUID, Scope> scopes, UUID selfShip) {
        final var uiBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        final var uiUser = AuthenticatedUserInfo.getUiUser();
        final var clientType = AuthenticatedUserInfo.getClientType();

        final var groupIds = memberRepository
                .findAllGroupIdsByUserId(uiUser)
                .stream()
                .map(Member::getGroupId)
                .toList();

        final var groups = switch (clientType) {
            case APP -> groupRepository.findAllByUser(groupIds, uiBusinessUnit, true);
            case DASHBOARD, MACHINE -> groupRepository.findAllByUser(groupIds, uiBusinessUnit, false);
        };

        for (final var group : groups) {
            if (group.isGrantOnAllScope())
                group.getScopes().addAll(scopes.keySet());
        }

        if (selfShip == null || groups.isEmpty())
            return groups;

        for (final var group : groups) {
            if (group.isGrantOnSelfShipScope())
                group.getScopes().add(selfShip);
        }

        return groups;
    }

    private Map<UUID, ScopedResourceDto> initializeMap(Map<UUID, Scope> scopes, UUID selfShip, List<Group> groups) {
        final var map = new HashMap<UUID, ScopedResourceDto>();
        for (final var group : groups) {
            for (final var scopeId : group.getScopes()) {
                final var scope = scopes.get(scopeId);
                if (scope == null)
                    continue;

                final var scopedResourceDto = initializeScopedResource(scope, selfShip);
                map.putIfAbsent(scopeId, scopedResourceDto);
            }
        }

        return map;
    }

    private ScopedResourceDto initializeScopedResource(Scope scope, UUID selfShip) {
        final var scopeId = scope.getId();
        final var isSelfShip = scopeId.equals(selfShip);
        return new ScopedResourceDto(
                scope.getId(),
                scope.getUiBusinessUnit(),
                scope.getName(),
                scope.getType(),
                scope.getUiImage(),
                isSelfShip,
                new HashSet<>());
    }


    // NEW GIO, usato per allGrantedScope
    private List<Group> getMergedGroup(Map<UUID, Scope> scopes, UUID selfShip, UUID uiBusinessUnit,
                                       UUID uiUser, ClientType clientType) {

        final var groupIds = memberRepository
                .findAllGroupIdsByUserId(uiUser)
                .stream()
                .map(Member::getGroupId)
                .toList();

        final var groups = switch (clientType) {
            case APP -> groupRepository.findAllByUser(groupIds, uiBusinessUnit, true);
            case DASHBOARD, MACHINE -> groupRepository.findAllByUser(groupIds, uiBusinessUnit, false);
        };

        for (final var group : groups) {
            if (group.isGrantOnAllScope())
                group.getScopes().addAll(scopes.keySet());
        }

        if (selfShip == null || groups.isEmpty())
            return groups;

        for (final var group : groups) {
            if (group.isGrantOnSelfShipScope())
                group.getScopes().add(selfShip);
        }

        return groups;
    }


    @Override
    public Collection<ScopedResourceDto> getGrants(UUID uiBusinessUnit, UUID selfShip,UUID uiUser, ClientType clientType) {
        final var scopes = scopeRepository
                .findAllByUiBusinessUnit(uiBusinessUnit)
                .stream()
                .map(scope -> Map.entry(scope.getId(), scope))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        final var groups = getMergedGroup(scopes, selfShip, uiBusinessUnit, uiUser, clientType);

        if (groups.isEmpty())
            return List.of();

        final var result = initializeMap(scopes, selfShip, groups);

        for (final var group : groups) {

            for (final var scopeId : group.getScopes()) {
                final var scopedResourceDto = result.get(scopeId);
                final var resourceGroups = scopedResourceDto.getResourceGroups();

                for (final var resourceGrant : group.getResourceGrants()) {
                    final var resourceInfo = resourceResolver.resolve(resourceGrant.getUiResource());
                    if (resourceInfo == null)
                        continue;

                    final var resourceGroup = getResourceGroup(resourceGroups, resourceInfo);
                    final var resource = getResource(resourceGroup, resourceInfo);

                    if (!resourceGrant.getGrants().isEmpty()) {
                        resource.getGrants().addAll(resourceGrant.getGrants());
                        resourceGroup.getResources().add(resource);
                        resourceGroups.add(resourceGroup);
                    }
                }
            }
        }

        return result.values()
                .stream()
                .sorted(Comparator.comparing(ScopedResourceDto::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
