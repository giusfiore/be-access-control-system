package com.msccruises.host.app.acs.config.client.filter.dto;

import lombok.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RestErrorResponseInfo {
    private HttpStatus errorCode;
    private String responseBody;
    private HttpHeaders responseHeaders;
}
