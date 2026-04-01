package com.msccruises.host.app.acs.config.security;

import com.msccruises.host.app.acs.security.client.TokenExchangeClientAuthenticationConverter;
import com.msccruises.host.app.acs.security.client.TokenExchangeClientTokenAuthenticationProvider;
import com.msccruises.host.app.acs.security.provider.DelegatingOAuth2TokenExchangeAuthenticationProvider;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2TokenExchangeAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.util.List;

@Configuration
@AllArgsConstructor
public class SecurityFilterChainsConfiguration {
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        return new RegisteredClientRepository() {
            @Override
            public void save(RegisteredClient registeredClient) {
                //not implemented
            }

            @Override
            public RegisteredClient findById(String id) {
                return null;
            }

            @Override
            public RegisteredClient findByClientId(String clientId) {
                return null;
            }
        };
    }

    @Bean
    @Order(250)
    public SecurityFilterChain accountCreationFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/accounts/create")
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    @Order(300)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http,
                                                                      AccessDeniedHandler accessDeniedHandler,
                                                                      DelegatingOAuth2TokenExchangeAuthenticationProvider tokenExchangeAuthenticationProvider,
                                                                      AuthenticationEntryPoint authenticationEntryPoint,
                                                                      AuthenticationFailureHandler authenticationFailureHandler) throws Exception {
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);

        http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
                .clientAuthentication(customizer -> customizer
                        .authenticationConverter(new TokenExchangeClientAuthenticationConverter())
                        .authenticationProvider(new TokenExchangeClientTokenAuthenticationProvider())
                        .errorResponseHandler(authenticationFailureHandler))
                .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                        .authenticationProviders(providers -> changeTokenExchangeAuthenticationProvider(providers, tokenExchangeAuthenticationProvider))
                        .errorResponseHandler(authenticationFailureHandler));

        http.exceptionHandling(exceptions -> exceptions
                .accessDeniedHandler(accessDeniedHandler)
                .authenticationEntryPoint(authenticationEntryPoint));

        return http.build();
    }

    private void changeTokenExchangeAuthenticationProvider(List<AuthenticationProvider> authenticationProviders,
                                                           DelegatingOAuth2TokenExchangeAuthenticationProvider tokenExchangeAuthenticationProvider) {
        authenticationProviders
                .removeIf(OAuth2TokenExchangeAuthenticationProvider.class::isInstance);

        authenticationProviders.add(tokenExchangeAuthenticationProvider);
    }
}
