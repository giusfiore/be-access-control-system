package com.msccruises.host.app.acs.entities.groups;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceGrant {
    private UUID uiResourceGroup;
    private UUID uiResource;
    private Set<String> grants;

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        ResourceGrant that = (ResourceGrant) object;
        return Objects.equals(uiResourceGroup, that.uiResourceGroup) && Objects.equals(uiResource, that.uiResource);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(uiResourceGroup);
    }
}
