package com.msccruises.host.app.acs.services.users.dto.user.nested;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class MembershipDto {
    @Schema(description = "UUID that identifies the group", example = "bea0b4e2-cbc4-469d-95db-fd6900d02126")
    private UUID uiGroup;

    @Schema(description = "Name of the group", example = "Admin Group")
    private String name;

    @Schema(description = "The time when the user was added to the group", example = "2021-01-01T00:00:00")
    private Instant from;
}
