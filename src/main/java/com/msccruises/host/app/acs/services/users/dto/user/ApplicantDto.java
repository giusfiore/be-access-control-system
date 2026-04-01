package com.msccruises.host.app.acs.services.users.dto.user;

import com.msccruises.host.app.acs.entities.user.host.Position;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class ApplicantDto extends MinimalUserDto {
    @Schema(description = "The uiEmployee of the user", example = "670e2526-4b14-800d-a602-1c86a6e3ee73")
    private UUID uiEmployee;

    @Schema(description = "The employeeId of the user", example = "1256")
    private Integer employeeId;

    @Schema(description = "First name of the entity", example = "John")
    private String firstName;

    @Schema(description = "Last name of the entity", example = "Doe")
    private String lastName;

    @Schema(description = "Email of the entity", example = "john.doe@gmail.com")
    private String email;

    @Schema(description = "Contains information about the position of the user")
    private Position position;
}
