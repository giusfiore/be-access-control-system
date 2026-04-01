package com.msccruises.host.app.acs.config.client.entra;

import com.msccruises.host.app.acs.config.client.filter.RestErrorMonitoringFilter;
import com.msccruises.host.app.acs.config.client.filter.dto.RestError;
import com.msccruises.host.app.client.filters.Oauth2ClientCredentialFilter;
import com.msccruises.host.app.commons.error.ProxyException;
import com.msccruises.host.app.commons.utils.TracingUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.http.codec.ClientCodecConfigurer;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.View;

import java.util.function.Consumer;

@Component
public class EntraClientConfig {

    @Bean(name = "entraClient")
    public WebClient entraClient(OAuth2AuthorizedClientManager clientManager,
                                 Consumer<ClientCodecConfigurer> clientCodecConfigurer,
                                 WebClient.Builder builder,
                                 ApplicationEventPublisher eventPublisher, View error) {

        return builder
                .codecs(clientCodecConfigurer)
                .filter(new Oauth2ClientCredentialFilter(clientManager, "entra-integration"))
                .filter(new RestErrorMonitoringFilter(eventPublisher, this::map, this::isErro, TracingUtils::getTraceId))
                .build();
    }

    private boolean isErro(ClientResponse response) {
        return response.statusCode().isError();
    }

    private Throwable map(RestError restError) {
        return new ProxyException(
                "Cannot complete the request: " + restError,
                restError.getErrorCode(),
                restError.getUri(),
                "The system cannot comunicate with Entra");
    }
}
