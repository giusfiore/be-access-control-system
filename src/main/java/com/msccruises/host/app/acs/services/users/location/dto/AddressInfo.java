package com.msccruises.host.app.acs.services.users.location.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddressInfo {
    @Schema(description = "The street of the address",
            example = "Via della Liberazione 126")
    private String address;
    @Schema(description = "The postal code of the address",
            example = "00187")
    private String postalCode;
    @Schema(description = "The city of the address",
            example = "BARCELONA")
    private String city;
    @Schema(description = "The telephone corresponding to the address",
            example = "+34 9350 8230 2")
    private String telephoneNumber;
    @Schema(description = "The email corresponding to the address",
            example = "email@email")
    private String email;
}
