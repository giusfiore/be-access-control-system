package com.msccruises.host.app.acs.entities.resource;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.*;

import java.util.ArrayList;
import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resource extends UuidIdentifiedEntity {
    private String name;
    private ResourceType type;
    private String key;

    @Getter(AccessLevel.NONE)
    private Collection<String> grants;

    @Getter(AccessLevel.NONE)
    private Collection<Template> templates;

    public Collection<String> getGrants() {
        if(grants == null)
            grants = new ArrayList<>();
        return grants;
    }

    public Collection<Template> getTemplates() {
        if(templates == null)
            templates = new ArrayList<>();
        return templates;
    }
}
