package com.msccruises.host.app.acs.config.client.entra;

import com.msccruises.host.app.acs.config.client.entra.dto.EntraMemberDto;
import com.msccruises.host.app.acs.config.client.entra.dto.PagedEntraResponse;
import com.msccruises.host.app.commons.error.ProxyException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;

@Component
public class EntraProxy {

    private final WebClient webClient;

    public EntraProxy(@Qualifier("entraClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public PagedEntraResponse<EntraMemberDto> getMembers(@NonNull URI uri) {
        try {
            final var response = webClient
                    .get()
                    .uri(uri)
                    .retrieve()
                    .toEntity(EntraGroupResponse.class)
                    .block();

            if (response == null)
                throw new ProxyException(
                        "Error while calling Entra no response",
                        HttpStatus.BAD_GATEWAY,
                        uri.toString(),
                        "An error occurred while trying to retrieve the members from Entra");

            return response.getBody();
        } catch (ProxyException e) {
            throw e;
        } catch (Exception e) {
            throw new ProxyException(
                    "Error while calling Entra",
                    HttpStatus.BAD_GATEWAY,
                    e,
                    uri.toString(),
                    "An error occurred while trying to retrieve the members from Entra");
        }
    }

    private static class EntraGroupResponse extends PagedEntraResponse<EntraMemberDto> {

    }
}
