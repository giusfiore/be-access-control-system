package com.msccruises.host.app.acs.services.scopes;

import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ScopeService {
    List<ScopeDto> getAllScopes();
    List<ScopeDto> findOrThrow(Set<UUID> uiScopes);
}
