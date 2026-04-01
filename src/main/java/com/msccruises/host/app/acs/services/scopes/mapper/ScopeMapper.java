package com.msccruises.host.app.acs.services.scopes.mapper;

import com.msccruises.host.app.acs.entities.scope.Scope;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ScopeMapper {
    @Mapping(target = "selfShip", ignore = true)
    ScopeDto toDto(Scope scope);

    List<ScopeDto> toDtos(List<Scope> scope);
}
