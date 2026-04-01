package com.msccruises.host.app.acs.services.scopes;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import com.msccruises.host.app.acs.entities.scope.ScopeRepository;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
import com.msccruises.host.app.acs.services.scopes.mapper.ScopeMapper;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class DefaultScopeService implements ScopeService {
    private final ScopeRepository scopeRepository;

    private final ScopeMapper scopeMapper;

    @Override
    public List<ScopeDto> getAllScopes() {
        final var scopes = scopeRepository
                .findAllByUiBusinessUnit(AuthenticatedUserInfo.getUiBusinessUnit());

        return scopeMapper.toDtos(scopes);
    }

    @Override
    public List<ScopeDto> findOrThrow(Set<UUID> uiScopes) {
        final var scopes = scopeRepository.findAllById(uiScopes);
        if(scopes.size() == uiScopes.size())
            return scopeMapper.toDtos(scopes);

        var differences = new HashSet<>(uiScopes);
        differences.removeAll(
                scopes.stream()
                        .map(UuidIdentifiedEntity::getId)
                        .collect(Collectors.toSet()));
        throw new ElementNotFoundException(
                String.format("Some scopes are not found: %s", differences));
    }
}
