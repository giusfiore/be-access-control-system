package com.msccruises.host.app.acs.entities.groups;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.lang.NonNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class Group extends UuidIdentifiedEntity {
    private UUID uiBusinessUnit;

    private String name;

    private boolean deleted;

    private String description;

    private String sourceTemplate;

    private boolean admin;

    private boolean host;

    @Getter(AccessLevel.NONE)
    private Set<UUID> scopes;

    @Getter(AccessLevel.NONE)
    private Set<ResourceGrant> resourceGrants;

    private OrganizationScope organizationScope;

    private boolean grantOnSelfShipScope;

    private boolean grantOnAllScope;

    @NonNull
    public Set<UUID> getScopes() {
        if(scopes == null)
            scopes = new HashSet<>();
        return scopes;
    }

    @NonNull
    public Set<ResourceGrant> getResourceGrants() {
        if(resourceGrants == null)
            resourceGrants = new HashSet<>();
        return resourceGrants;
    }
}
