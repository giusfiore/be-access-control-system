package com.msccruises.host.app.acs.entities.groups;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationScope {
    private OrganizationLevel organizationLevel;
    private UUID uiItem;

    @Override
    public String toString() {
        return "OrganizationScope{" +
                "organizationScope=" + organizationLevel +
                ", uiItem=" + uiItem +
                '}';
    }
}
