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
public class PortInfoDto {
    private UUID uiPort;
    private CountryDto country;
    @JsonAlias("ISO3")
    private String iso2;
    @JsonAlias("ISO23")
    private String iso23;
    private String description;
    private Double latitude;
    private Double longitude;
}
