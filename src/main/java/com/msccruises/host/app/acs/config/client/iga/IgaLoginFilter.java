package com.msccruises.host.app.acs.config.client.iga;

import com.msccruises.host.app.commons.error.ServiceException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.web.reactive.function.client.*;
import reactor.core.publisher.Mono;

@Slf4j
public class IgaLoginFilter implements ExchangeFilterFunction {
    private final String authString;
    private final String loginUrl;

    public IgaLoginFilter(String authString, String loginUrl) {
        this.authString = authString;
        this.loginUrl = loginUrl;
    }

    @NonNull
    @Override
    public Mono<ClientResponse> filter(@NonNull ClientRequest request,
                                       @NonNull ExchangeFunction next) {
        WebClient loginClient = WebClient.create();

        return loginClient.post()
                .uri(loginUrl)
                .bodyValue(new AuthRequest(authString))
                .exchangeToMono(this::retrieveCookie)
                .flatMap(cookie -> forwardRequest(request, next, cookie));
    }

    private Mono<String> retrieveCookie(ClientResponse response){
        if (response.statusCode().is2xxSuccessful()) {
            final var rawCookies = response.headers()
                    .asHttpHeaders()
                    .get("set-cookie");

            if(rawCookies != null)
                return Mono.just(rawCookies
                        .stream()
                        .reduce((s1, s2) -> s1 + "; " + s2)
                        .orElse(""));
        }

        return Mono.error(
                new ServiceException(
                        "Failed to retrieve Set-Cookie header from login response.",
                        HttpStatus.BAD_GATEWAY));
    }

    private Mono<ClientResponse> forwardRequest(ClientRequest request, ExchangeFunction next, String cookie) {
        ClientRequest authorizedRequest = ClientRequest.from(request)
                .header("Cookie", cookie)
                .build();

        return next.exchange(authorizedRequest);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    private static class AuthRequest{
        private String authString;
    }
}
