package com.msccruises.host.app.acs.entities.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserGroup {
    private UUID uiGroup;
    private String name;
    private Instant from;

    public static UserGroup create(UUID uiGroup, String name) {
        return new UserGroup(uiGroup, name, Instant.now());
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof final UserGroup userGroup)) return false;

        return Objects.equals(uiGroup, userGroup.uiGroup);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(uiGroup);
    }
}
