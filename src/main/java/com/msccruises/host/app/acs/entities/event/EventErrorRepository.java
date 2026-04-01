package com.msccruises.host.app.acs.entities.event;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface EventErrorRepository extends MongoRepository<EventError, UUID> {
}
