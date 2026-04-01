package com.msccruises.host.app.acs.services.resources;

import com.msccruises.host.app.acs.entities.groups.GroupRepository;
import com.msccruises.host.app.acs.entities.groups.ResourceGrant;
import com.msccruises.host.app.acs.entities.resource.ResourceGroupRepository;
import com.msccruises.host.app.acs.services.resources.dto.ResourceDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceTemplateDto;
import com.msccruises.host.app.acs.services.resources.mapper.ResourceMapper;
import com.msccruises.host.app.acs.services.resources.rto.ResourceGroupRto;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@AllArgsConstructor
public class DefaultResourceService implements ResourceService {
    private final ResourceGroupRepository resourceGroupRepository;

    private final ResourceMapper resourceMapper;
    private final GroupRepository groupRepository;

    @Override
    public Collection<ResourceGroupDto> getAll() {
        final var resourceGroups = resourceGroupRepository.findAll();
        return resourceMapper.toDto(resourceGroups);
    }

    @Override
    public Collection<ResourceTemplateDto> getTemplates() {
        final var resourceGroups = resourceGroupRepository.findAll();
        return resourceMapper.toTemplatesDto(resourceGroups);
    }

    @Override
    @Transactional
    public Collection<ResourceGroupDto> updateResources(@NonNull Collection<ResourceGroupRto> resourceGroupRtos) {
        final var resources = resourceGroupRtos
                .stream()
                .map(this::put)
                .toList();

        final var resourcesGrants = resources
                .stream()
                .flatMap(this::toResourceGrant)
                .collect(Collectors.toSet());

        final var updatedGroups = groupRepository.findAllByAdminIsTrueAndDeletedIsFalse()
                .stream()
                .peek(group -> group.setResourceGrants(resourcesGrants))
                .toList();

        groupRepository.saveAll(updatedGroups);

        return resources;
    }

    private Stream<ResourceGrant> toResourceGrant(ResourceGroupDto resourceGroupDto) {
        return resourceGroupDto
                .getResources()
                .stream()
                .map(resourceDto -> new ResourceGrant(
                        resourceGroupDto.getUiResourceGroup(),
                        resourceDto.getUiResource(),
                        resourceDto.getGrants()));
    }

    @Override
    public ResourceGroupDto put(@NonNull ResourceGroupRto groupRto) {
        final var groupOpt = resourceGroupRepository.findById(groupRto.getId());

        var group = groupOpt
                .map(g -> resourceMapper.updateResourceGroup(g, groupRto))
                .orElseGet(() -> resourceMapper.toResourceGroup(groupRto));

        group = resourceGroupRepository.save(group);

        return resourceMapper.toResourceGroupDto(group);
    }

    @Override
    public Collection<ResourceGroupDto> find(Set<ResourceGrant> resourceGrants) {

        //get the uis of resourceGroup groups to find
        final var uiResourceGroups = resourceGrants
                .stream()
                .map(ResourceGrant::getUiResourceGroup)
                .collect(Collectors.toSet());

        //find all the resource groups in one query
        final var resourceGroups = resourceGroupRepository.findAllById(uiResourceGroups);

        Map<UUID, ResourceGroupDto> resourceGroupDtoMap = new HashMap<>();
        for(ResourceGrant resourceGrant: resourceGrants) {
            final var uiResourceGroup = resourceGrant.getUiResourceGroup();
            final var uiResource = resourceGrant.getUiResource();

            //if the resourceGroup does not exists, throw an exception
            final var resourceGroup = resourceGroups
                    .stream()
                    .filter(rg -> rg.getId().equals(uiResourceGroup))
                    .findFirst()
                    .orElseThrow(() -> {
                        var message = String.format("Resource group not found by: %s", uiResourceGroup);
                        return new ElementNotFoundException(message);
                    });

            //if the resource does not exists, throw an exception
            final var resource = resourceGroup
                    .getResources()
                    .stream()
                    .filter( r -> Objects.equals( r.getId(), uiResource ))
                    .findFirst()
                    .orElseThrow(() -> {
                        var message = String.format("Resource not found by: %s", uiResource);
                        return new ElementNotFoundException(message);
                    });

            //create the resourceGroupDto if it does not exist in the map
            var resourceGroupDto = resourceGroupDtoMap
                    .computeIfAbsent(
                            resourceGroup.getId(),
                            k -> new ResourceGroupDto(k, resourceGroup.getName()));

            //intersection between the grants of the resource and the resourceGrant
            var intersectedGrants = resourceGrant.getGrants()
                    .stream()
                    .map(String::toLowerCase)
                    .collect(Collectors.toCollection(HashSet::new));

            intersectedGrants.retainAll(
                    resource.getGrants()
                            .stream()
                            .map(String::toLowerCase)
                            .collect(Collectors.toCollection(HashSet::new)));

            //create the resourceDto, add the intersected grants and add it to the resourceGroupDto
            ResourceDto resourceDto = new ResourceDto(
                    resource.getId(),
                    resource.getName(),
                    resource.getType(),
                    intersectedGrants);

            resourceGroupDto
                    .getResources()
                    .add(resourceDto);
        }
        return new ArrayList<>(resourceGroupDtoMap.values());
    }

    @Override
    public void checkGrantsExistence(UUID uiResourceGroup,
                                     UUID uiResource,
                                     Set<String> grants){
        final var intersectedGrants = resourceGroupRepository.findById(uiResourceGroup)
                .orElseThrow(() -> {
                    var message = String.format("Resource group not found by: %s", uiResourceGroup);
                    return new ElementNotFoundException(message);
                })
                .getResources()
                .stream()
                .filter(r -> Objects.equals(r.getId(), uiResource))
                .findFirst()
                .orElseThrow(() -> {
                    var message = String.format("Resource not found by: %s", uiResource);
                    return new ElementNotFoundException(message);
                })
                .getGrants()
                .stream()
                .filter(Objects::nonNull)
                .filter(grants::contains)
                .collect(Collectors.toSet());

        if(intersectedGrants.size() == grants.size())
            return;

        var notFoundGrants = new HashSet<>(grants);
        notFoundGrants.removeAll(intersectedGrants);
        throw new ElementNotFoundException(
                String.format("Some grants are not found: %s, uiResourceGroup: %s, id: %s",
                        notFoundGrants, uiResourceGroup, uiResource));
    }
}
