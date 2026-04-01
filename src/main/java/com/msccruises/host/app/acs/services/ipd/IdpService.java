package com.msccruises.host.app.acs.services.ipd;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;

public interface IdpService {
    boolean support(ProvidersKey providerKey);

    void addUserToGroup(IdpGroupType groupType, ProviderMapping providerMapping);

    void removeUserFromGroup(IdpGroupType groupType, ProviderMapping providerMapping);
}
