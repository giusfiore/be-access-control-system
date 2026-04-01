package com.msccruises.host.app.acs.services.resources.mapper;

import com.msccruises.host.app.acs.entities.resource.Resource;
import com.msccruises.host.app.acs.entities.resource.ResourceGroup;
import com.msccruises.host.app.acs.services.resources.dto.ResourceDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceTemplateDto;
import com.msccruises.host.app.acs.services.resources.rto.ResourceGroupRto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.*;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ResourceMapper {

    default Set<ResourceGroupDto> toDto(Collection<ResourceGroup> resourceGroups) {
        return resourceGroups.stream()
                .map(this::toResourceGroupDto)
                .collect(Collectors.toSet());
    }

    default ResourceGroupDto toResourceGroupDto(ResourceGroup resourceGroup) {
        var resources = resourceGroup.getResources();

        if (resources == null)
            return new ResourceGroupDto(resourceGroup.getId(),
                    resourceGroup.getName(),
                    Collections.emptySet());

        final var resourcesDto = resourceGroup.getResources()
                .stream()
                .map(this::toResourceDto)
                .collect(Collectors.toSet());

        return new ResourceGroupDto(
                resourceGroup.getId(),
                resourceGroup.getName(),
                resourcesDto);
    }

    @Mapping(target = "uiResource", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "grants", source = "grants")
    ResourceDto toResourceDto(Resource resource);

    ResourceGroup toResourceGroup(ResourceGroupRto resourceGroupRto);

    default List<ResourceTemplateDto> toTemplatesDto(Collection<ResourceGroup> resourceGroups) {
        if (resourceGroups == null)
            return Collections.emptyList();

        final var templateResourceGroups = new HashMap<MapKey, ResourceGroupDto>();
        for (final var resourceGroup : resourceGroups) {
            final var resourceGroupId = resourceGroup.getId();
            final var resourceGroupName = resourceGroup.getName();

            final var resources = resourceGroup.getResources();

            for (final var resource : resources) {
                final var resourceId = resource.getId();
                final var resourceName = resource.getName();
                final var resourceType = resource.getType();

                final var templates = resource.getTemplates();
                if (templates == null)
                    continue;
                for (final var template : templates) {
                    final var templateName = template.getName();
                    templateResourceGroups
                            .computeIfAbsent(
                                    new MapKey(templateName, resourceGroupName),
                                    k -> new ResourceGroupDto(resourceGroupId, resourceGroupName))
                            .getResources()
                            .add(new ResourceDto(resourceId, resourceName, resourceType, template.getGrants()));
                }
            }
        }

        return templateResourceGroups
                .entrySet()
                .stream()
                .reduce(new HashMap<>(), this::accumulate, this::combine)
                .entrySet()
                .stream()
                .map(entry -> new ResourceTemplateDto(entry.getKey(), entry.getValue()))
                .toList();
    }

    private Map<String, Set<ResourceGroupDto>> combine(Map<String, Set<ResourceGroupDto>> map1, Map<String, Set<ResourceGroupDto>> map2) {
        map1.putAll(map2);
        return map1;
    }

    private Map<String, Set<ResourceGroupDto>> accumulate(Map<String, Set<ResourceGroupDto>> map, Map.Entry<MapKey, ResourceGroupDto> entry) {
        map.computeIfAbsent(entry.getKey().templateName(), k -> new HashSet<>()).add(entry.getValue());
        return map;
    }

    record MapKey(String templateName, String resourceGroupName) {
    }

    @Mapping(target = "group.id", ignore = true)
    @Mapping(target = "resources", source = "resources")
    ResourceGroup updateResourceGroup(@MappingTarget ResourceGroup group, ResourceGroupRto groupRto);
}
