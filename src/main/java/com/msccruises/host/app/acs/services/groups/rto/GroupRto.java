package com.msccruises.host.app.acs.services.groups.rto;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GroupRto {
    @NotNull(groups = {ValidationGroups.Create.class})
    private String name;

    @Length(max = 600)
    private String description;

    @Length(max = 100)
    private String sourceTemplate;

    private Boolean deleted;

    @Getter(AccessLevel.NONE)
    private Set<@NotNull UUID> scopes;

    private Set<UUID> users;

    public Set<UUID> getUsers() {
        if (users == null || users.isEmpty())
            return users;

        return users
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Getter(AccessLevel.NONE)
    private List<@NotNull ResourceGrantRto> resourceGrants;

    @NotNull(groups = {ValidationGroups.Create.class})
    private OrganizationScopeRto organizationScope;

    @NotNull(groups = {ValidationGroups.Create.class})
    private Boolean grantOnSelfShipScope;

    @NotNull(groups = {ValidationGroups.Create.class})
    private Boolean grantOnAllScope;

    public Set<UUID> getScopes() {
        if (scopes == null)
            scopes = new HashSet<>();
        return scopes;
    }

    public List<ResourceGrantRto> getResourceGrants() {
        if (resourceGrants == null)
            resourceGrants = new ArrayList<>();
        return resourceGrants;
    }

    public OrganizationScopeRto getOrganizationScope() {
        if (organizationScope == null)
            organizationScope = new OrganizationScopeRto(
                    OrganizationLevel.BUSINESS_UNIT,
                    AuthenticatedUserInfo.getUiBusinessUnit());

        return organizationScope;
    }
}
