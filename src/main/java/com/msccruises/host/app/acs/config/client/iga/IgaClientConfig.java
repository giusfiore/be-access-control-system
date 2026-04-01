package com.msccruises.host.app.acs.config.client.iga;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.codec.ClientCodecConfigurer;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.function.Consumer;

@Configuration
public class IgaClientConfig {

    @Bean(name = "igaClient")
    public WebClient igaClient(
            @Value("${host-app.clients.registrations.iga.auth-string}") String authString,
            @Value("${host-app.clients.registrations.iga.login-uri}") String loginApiUrl,
            Consumer<ClientCodecConfigurer> clientCodecConfigurer,
            WebClient.Builder builder){
        return builder
                .codecs(clientCodecConfigurer)
                .filter(new IgaLoginFilter(authString, loginApiUrl))
                .build();
    }
}
