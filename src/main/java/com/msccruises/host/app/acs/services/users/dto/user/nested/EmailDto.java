package com.msccruises.host.app.acs.services.users.dto.user.nested;

import com.msccruises.host.app.acs.entities.user.contact.ContactType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmailDto {
    @Schema(description = "Contains the email contact", example = "fake.user@gmail.com")
    private String email;

    @Schema(description = "Contains type of the email", example = "PERSONAL")
    private ContactType contactType;

    @Schema(description = "Inform if this email is the primary", example = "true")
    private Boolean primary;
}
