package com.msccruises.host.app.acs.services.users.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class MinimalUserDto {
    @Schema(description = "the uuid that identify the user in the system", example = "bea0b4e2-cbc4-469d-95db-fd6900d02126")
    private UUID uiUser;

    @Schema(description = "Full name of the entity", example = "John Doe")
    private String fullName;

    @Schema(description = "the uuid that identify the image of the user", example = "bea0b4e2-cbc4-469d-95db-fd6900d02126")
    public UUID getUiImage() {
        return uiUser;
    }
}
