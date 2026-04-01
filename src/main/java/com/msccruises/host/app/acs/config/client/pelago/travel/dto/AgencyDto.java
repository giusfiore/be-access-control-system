package com.msccruises.host.app.acs.config.client.pelago.travel.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class AgencyDto {
    private UUID uiPortAgency;
    private String address;
    private String postalCode;
    private String city;
    private String phoneContact;
    private String email;
}
