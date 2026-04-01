package com.msccruises.host.app.acs.config.client.filter;

import org.springframework.web.reactive.function.client.ClientResponse;

public interface ErrorTester {
    boolean isError(ClientResponse response);
}
