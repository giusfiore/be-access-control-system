package com.msccruises.host.app.acs.config.client.pelago.travel;

import com.msccruises.host.app.acs.config.client.pelago.travel.dto.AgencyResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.UUID;

public interface TravelProxy {
    @Cacheable("agency")
    @GetExchange("/{uiPort}/agency")
    AgencyResponse getAgencyByUiPort(@PathVariable("uiPort") UUID uiPort);
}
