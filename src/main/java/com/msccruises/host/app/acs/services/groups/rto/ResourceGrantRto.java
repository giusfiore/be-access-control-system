package com.msccruises.host.app.acs.services.groups.rto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceGrantRto {

    @NotNull
    private UUID uiResourceGroup;

    @NotNull
    private UUID uiResource;

    private Set<@NotNull String> grants;

    public Set<@NotNull String> getGrants() {
        if (grants == null)
            grants = Set.of();

        return grants;
    }
}
