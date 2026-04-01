package com.msccruises.host.app.acs.services.users.dto.user.nested;

import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class IdentitiesDto {
    @Schema(description = "The key that identify the external provider", example = "EXPLORA_OKTA")
    private ProvidersKey providerKey;

    @Schema(description = "The external id of the user", example = "1s2g3jk4k5k6")
    private String externalId;

    @Schema(description = "The subject for the user on the idp", example = "test.ok@explorahosts.com")
    private String subject;
}
