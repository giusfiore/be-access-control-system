package com.msccruises.host.app.acs.security.provider.delegate.resolver.resource;

import com.msccruises.host.app.acs.entities.resource.ResourceGroup;
import com.msccruises.host.app.acs.entities.resource.ResourceGroupRepository;
import com.msccruises.host.app.acs.entities.resource.ResourceType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AuthorizationServiceException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Slf4j
@Component
@org.springframework.context.annotation.Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DefaultResourceResolver implements ResourceResolver {
    public static final String INVALID_RESOURCE_ACCESS_REQUEST = "invalid resource access request";

    private final ConcurrentHashMap<UUID, ResourceInfo> resourcesInfo;
    private final ConcurrentHashMap<String, ResourceKeyPair> resourceDictionary;
    private final ConcurrentHashMap<String, ResourceKeyPair> kpiDictionary;

    public DefaultResourceResolver(ResourceGroupRepository repository) {
        this.resourcesInfo = new ConcurrentHashMap<>();
        this.resourceDictionary = new ConcurrentHashMap<>();
        this.kpiDictionary = new ConcurrentHashMap<>();

        final var allResources = repository.findAll();

        allResources
                .stream()
                .flatMap(this::toResourceInfo)
                .forEach(resourceInfo -> resourcesInfo.put(resourceInfo.uiResource(), resourceInfo));
        allResources
                .stream()
                .map(this::toPlainResource)
                .flatMap(List::stream)
                .forEach(this::addToDictionary);
    }

    private Stream<ResourceInfo> toResourceInfo(ResourceGroup resourceGroup) {
        final var uiResourceGroup = resourceGroup.getId();
        final var resourceGroupName = resourceGroup.getName();
        return resourceGroup
                .getResources()
                .stream()
                .map(resource -> new ResourceInfo(
                        uiResourceGroup,
                        resourceGroupName,
                        resource.getId(),
                        resource.getName(),
                        resource.getType()));
    }

    private List<ResourceKeyPair> toPlainResource(ResourceGroup resourceGroup) {
        final var resources = resourceGroup.getResources();

        if (resources == null)
            return List.of();

        return resourceGroup
                .getResources()
                .stream()
                .filter(Objects::nonNull)
                .filter(resource -> resource.getId() != null && resource.getKey() != null)
                .map(resource -> new ResourceKeyPair(resource.getType(), resource.getKey(), resource.getId()))
                .toList();
    }

    private void addToDictionary(ResourceKeyPair resourceKeyPair) {
        final var dictionary = switch (resourceKeyPair.resourceType()) {
            case KPI -> kpiDictionary;
            case CONTENT -> resourceDictionary;
        };

        dictionary.put(resourceKeyPair.key(), resourceKeyPair);
    }

    @Nullable
    @Override
    public ResourceInfo resolve(UUID uiResource) {
        return resourcesInfo.get(uiResource);
    }

    @Override
    public ResourceKey resolve(@NonNull URI resource) {
        final var path = resource.getPath();
        log.debug("Resource resolver -> resolving resource from path: {}", path);
        if (path == null)
            throw new AuthorizationServiceException(INVALID_RESOURCE_ACCESS_REQUEST);

        final var segments = path.split("/");

        final ResourceKeyPair resourceKeyPair;
        if ("kpi".equals(segments[1])) {
            resourceKeyPair = kpiDictionary.get(segments[2]);
        } else if (segments.length >= 5 && segments[1].equals("survey") &&
                segments[2].equals("v2") && segments[3].equals("kpi")) {
            resourceKeyPair = kpiDictionary.get(segments[4]);
        } else {
            resourceKeyPair = resourceDictionary.get(segments[1]);
        }

        if (resourceKeyPair == null)
            throw new AuthorizationServiceException(INVALID_RESOURCE_ACCESS_REQUEST);

        return resourceKeyPair.asResourceInfo();
    }

    private record ResourceKeyPair(ResourceType resourceType, String key, UUID id) {
        public ResourceKey asResourceInfo() {
            return new ResourceKey(key(), id());
        }
    }
}
