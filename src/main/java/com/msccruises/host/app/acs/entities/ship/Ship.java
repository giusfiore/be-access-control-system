package com.msccruises.host.app.acs.entities.ship;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Getter
@Setter
@Document
@NoArgsConstructor
public class Ship extends UuidIdentifiedEntity {
    private String code;

    private String name;

    private UUID uiBusinessUnit;

    public Ship(
            UUID uiShip,
            String code,
            String name,
            UUID uiBusinessUnit) {
        this.id = uiShip;
        this.code = code;
        this.name = name;
        this.uiBusinessUnit = uiBusinessUnit;
    }
}
