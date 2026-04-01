package com.msccruises.host.app.acs.entities.scope;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.UUID;

public interface ScopeRepository extends MongoRepository<Scope, UUID> {
    List<Scope> findAllByUiBusinessUnit(UUID uiBusinessUnit);
}
