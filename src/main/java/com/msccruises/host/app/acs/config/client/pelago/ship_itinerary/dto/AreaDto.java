package com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AreaDto {

    private Short id;

    private String code;

    private String description;

    private String uid;
}
