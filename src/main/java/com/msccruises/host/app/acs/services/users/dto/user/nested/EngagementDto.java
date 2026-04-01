package com.msccruises.host.app.acs.services.users.dto.user.nested;

import com.msccruises.host.app.acs.entities.user.host.Position;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class EngagementDto {
    @Schema(description = "UUID that identifies the user in the pelago system", example = "bea0b4e2-cbc4-469d-95db-fd6900d02126")
    private UUID uiShip;

    @Schema(description = "Name of the ship", example = "MSC Seaview")
    private String shipName;

    @Schema(description = "Date of check out", example = "2021-01-01")
    private LocalDate checkOut;

    @Schema(description = "Date of check in", example = "2021-01-01")
    private LocalDate checkIn;

    @Schema(description = "Contains information about the position of the user")
    private Position position;
}
