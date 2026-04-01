package com.msccruises.host.app.acs.config.security;

import com.msccruises.host.app.acs.security.provider.DelegatingOAuth2TokenExchangeAuthenticationProvider;
import com.msccruises.host.app.acs.security.provider.delegate.DelegateAuthorizationProvider;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.client.ExternalAuthenticationInfoExtractor;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.resource.ResourceResolver;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;

import java.util.List;

@Configuration
public class TokenExchangeConfiguration {
    @Bean
    public DelegatingOAuth2TokenExchangeAuthenticationProvider delegatingOAuth2TokenExchangeAuthenticationProvider(
            List<DelegateAuthorizationProvider> subjectAuthenticationProviders,
            JwtGenerator jwtGenerator,
            @Qualifier("externalJwtDecoder") JwtDecoder jwtDecoder,
            ExternalAuthenticationInfoExtractor externalAuthenticationInfoExtractor,
            ResourceResolver resourceResolver) {
        return new DelegatingOAuth2TokenExchangeAuthenticationProvider(
                subjectAuthenticationProviders,
                jwtGenerator,
                jwtDecoder,
                externalAuthenticationInfoExtractor,
                resourceResolver);
    }
}
