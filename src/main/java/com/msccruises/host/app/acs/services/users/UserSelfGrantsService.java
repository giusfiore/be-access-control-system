package com.msccruises.host.app.acs.services.users;

import com.msccruises.host.app.acs.services.users.dto.grant.ScopedResourceDto;
import com.msccruises.host.app.resource.server.authentication.ClientType;

import java.util.Collection;
import java.util.UUID;

public interface UserSelfGrantsService {
    Collection<ScopedResourceDto> getGrants();
    Collection<ScopedResourceDto> getGrants(UUID uiBusinessUnit, UUID selfShip,UUID uiUser, ClientType clientType);
}
