package com.msccruises.host.app.acs.entities.scope;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class Scope extends UuidIdentifiedEntity {
    private UUID uiBusinessUnit;

    private String name;

    private UUID uiImage;

    private ScopeType type;

    private String code;
}
