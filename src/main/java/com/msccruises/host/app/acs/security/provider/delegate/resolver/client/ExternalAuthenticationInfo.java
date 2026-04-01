package com.msccruises.host.app.acs.security.provider.delegate.resolver.client;

import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.resource.server.authentication.ClientSource;
import com.msccruises.host.app.resource.server.authentication.ClientType;

import java.net.URL;
import java.util.UUID;

public record ExternalAuthenticationInfo(UUID uiBusinessUnit,
                                         URL issuer,
                                         ProvidersKey providersKey,
                                         ClientType clientType,
                                         ClientSource clientSource,
                                         String userId,
                                         String hostId) {
}
