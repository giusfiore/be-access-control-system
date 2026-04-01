package com.msccruises.host.app.acs.config.client.pelago.processor;

import com.msccruises.host.app.acs.config.client.pelago.processor.dto.CreationResponse;
import com.msccruises.host.app.acs.config.client.pelago.processor.dto.HostAppActionResultDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.time.LocalDate;
import java.util.UUID;

public interface ProcessorProxy {
    @DeleteExchange("/host-app/users/{employeeId}")
    HostAppActionResultDto deleteOktaAccount(
            @PathVariable Integer employeeId);

    @PostExchange("/host-app/users/{employeeId}")
    CreationResponse createOktaIdentity(
            @RequestHeader("selected-business-unit") UUID uiBusinessUnit,
            @PathVariable Integer employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth);
}
