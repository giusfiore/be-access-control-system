package com.msccruises.host.app.acs.entities.ship;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface ShipRepository extends MongoRepository<Ship, UUID> {
}
