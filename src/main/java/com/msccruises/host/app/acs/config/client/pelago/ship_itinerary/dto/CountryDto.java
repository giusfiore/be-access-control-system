package com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CountryDto {
    private short pkCountry;
    private UUID uiCountry;
    private String description;
    @JsonAlias("ISO2")
    private String iso2;
    @JsonAlias("ISO3")
    private String iso3;
}
