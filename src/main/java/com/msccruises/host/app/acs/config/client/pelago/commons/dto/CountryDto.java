package com.msccruises.host.app.acs.config.client.pelago.commons.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CountryDto {
    private int pkCountry;
    private String uiCountry;
    private String description;
    private String iso2;
    private String iso3;
}
