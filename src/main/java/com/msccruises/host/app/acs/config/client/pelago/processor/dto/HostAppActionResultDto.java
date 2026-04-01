package com.msccruises.host.app.acs.config.client.pelago.processor.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HostAppActionResultDto {
    private Boolean success;
    private String message;
}
