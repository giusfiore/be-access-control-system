package com.msccruises.host.app.acs.entities.resource;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface ResourceGroupRepository extends MongoRepository<ResourceGroup, UUID> {
}
