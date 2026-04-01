package com.msccruises.host.app.acs.services.ipd.impl;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.services.ipd.IdpGroupType;
import com.msccruises.host.app.acs.services.ipd.IdpService;
import com.msccruises.host.app.okta.client.properties.OktaGroup;
import com.msccruises.host.app.okta.client.proxy.OktaProxy;
import com.msccruises.host.app.okta.client.services.resolver.OktaGroupResolver;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@AllArgsConstructor
public class OktaIdpService implements IdpService {
    private final OktaProxy oktaProxy;
    private final OktaGroupResolver oktaGroupResolver;

    @Override
    public boolean support(ProvidersKey providerKey) {
        return ProvidersKey.EXPLORA_OKTA.equals(providerKey);
    }

    @Override
    public void addUserToGroup(IdpGroupType groupType, ProviderMapping providerMapping) {
        final var providerId = providerMapping.getExternalId();
        final var groupId = getGroupId(groupType);

        oktaProxy.addUserToGroup(groupId, providerId);
    }

    @Override
    public void removeUserFromGroup(IdpGroupType groupType, ProviderMapping providerMapping) {
        final var providerId = providerMapping.getExternalId();
        final var groupId = getGroupId(groupType);

        oktaProxy.removeUserFromGroup(groupId, providerId);
    }

    private String getGroupId(IdpGroupType groupType) {
        return switch (groupType) {
            case APP -> oktaGroupResolver.getGroupId(OktaGroup.HOST_APP);
            case DASHBOARD -> oktaGroupResolver.getGroupId(OktaGroup.DASHBOARD);
        };
    }
}
