package com.msccruises.host.app.acs.config.client.filter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.springframework.http.HttpHeaders;

@Getter
@Builder
@ToString
@AllArgsConstructor
public class RestErrorRequestInfo {
    private final String uri;
    private final String requestBody;
    private final HttpHeaders requestHeaders;
}
