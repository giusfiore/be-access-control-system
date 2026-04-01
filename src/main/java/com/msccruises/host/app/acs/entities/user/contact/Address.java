package com.msccruises.host.app.acs.entities.user.contact;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    private String street;

    private String postalCode;

    private String municipality;

    private String region;

    private String country;
}
