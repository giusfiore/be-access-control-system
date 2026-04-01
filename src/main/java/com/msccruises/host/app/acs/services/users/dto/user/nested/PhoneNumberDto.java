package com.msccruises.host.app.acs.services.users.dto.user.nested;

import com.msccruises.host.app.acs.entities.user.contact.PhoneType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PhoneNumberDto {
    @Schema(description = "Type of the phone", example = "Mobile")
    private PhoneType typePhone;
    @Schema(description = "Interational prefix", example = "+91")
    private String internationalCode;
    @Schema(description = "Phone number", example = "3331002011")
    private String number;
}


