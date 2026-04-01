package com.msccruises.host.app.acs.services.ipd;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;

public interface IdpServiceChainProxy {
    void addUserToGroup(IdpGroupType groupType, ProviderMapping providerMapping);

    void removeUserFromGroup(IdpGroupType groupType, ProviderMapping providerMapping);
}
