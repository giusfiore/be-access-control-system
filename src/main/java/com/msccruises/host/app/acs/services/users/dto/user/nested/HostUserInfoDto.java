package com.msccruises.host.app.acs.services.users.dto.user.nested;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class HostUserInfoDto {
    @Schema(description = "the uuid that identify the user in the pelagosystem",
            example = "bea0b4e2-cbc4-469d-95db-fd6900d02126")
    private UUID uiEmployee;

    @Schema(description = "the id that identify the user in the pelago system",
            example = "124563")
    private Integer employeeId;

    @Schema(description = "Provide information about the actual engagement of the user")
    private EngagementDto engagement;

    @Schema(description = "Number of new engagement proposals", example = "3")
    private int newEngagementCounter;
}
