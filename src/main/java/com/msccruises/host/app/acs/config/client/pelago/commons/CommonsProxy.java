package com.msccruises.host.app.acs.config.client.pelago.commons;

import com.msccruises.host.app.acs.config.client.pelago.commons.dto.PortDto;
import com.msccruises.host.app.acs.config.client.pelago.commons.dto.PortResponse;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import jakarta.validation.constraints.NotNull;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.UUID;

@HttpExchange
public interface CommonsProxy {
    @GetExchange("/ports/{uiPort}")
    PortResponse getPortByUiWrapped(@NotNull @PathVariable("uiPort") UUID uiPort);

    @Cacheable(cacheNames = "ports", key = "#uiPort")
    default PortDto getPortByUi(UUID uiPort) {
        final var response = getPortByUiWrapped(uiPort);
        if (response == null)
            throw new ElementNotFoundException("Port not found");

        return response.getResult();
    }
}