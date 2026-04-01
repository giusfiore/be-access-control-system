package com.msccruises.host.app.acs.entities.idp;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface IdentityProviderRepository extends MongoRepository<IdentityProvider, UUID> {
}
