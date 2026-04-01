package com.msccruises.host.app.acs.entities.resource;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Collection;
import java.util.HashSet;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class ResourceGroup extends UuidIdentifiedEntity {
    private String name;
    private String key;

    private Collection<Resource> resources;

    public Collection<Resource> getResources() {
        if (resources == null)
            resources = new HashSet<>();
        return resources;
    }
}
