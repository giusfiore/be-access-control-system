package com.msccruises.host.app.acs.config.client.pelago.processor.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreationResponse {
    private Integer status;
    private String obfuscatedEmail;
    private String oktaId;
    private String oktaLogin;
    private Boolean success;
    private String message;
}
