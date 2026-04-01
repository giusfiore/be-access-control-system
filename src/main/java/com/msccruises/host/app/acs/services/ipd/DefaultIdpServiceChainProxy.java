package com.msccruises.host.app.acs.services.ipd;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class DefaultIdpServiceChainProxy implements IdpServiceChainProxy {
    private final List<IdpService> services;

    private Optional<IdpService> getInterestedService(ProvidersKey providersKey) {
        return services
                .stream()
                .filter(service -> service.support(providersKey))
                .findFirst();
    }

    @Override
    public void addUserToGroup(IdpGroupType groupType, ProviderMapping providerMapping) {
        getInterestedService(providerMapping.getProviderKey())
                .ifPresent(service -> service.addUserToGroup(groupType, providerMapping));
    }

    @Override
    public void removeUserFromGroup(IdpGroupType groupType, ProviderMapping providerMapping) {
        getInterestedService(providerMapping.getProviderKey())
                .ifPresent(service -> service.removeUserFromGroup(groupType, providerMapping));
    }
}
