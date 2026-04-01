package com.msccruises.host.app.acs.security.provider.token;

import com.msccruises.host.app.acs.entities.idp.IdentityProvider;
import com.msccruises.host.app.acs.entities.idp.IdentityProviderRepository;
import com.msccruises.host.app.acs.security.provider.token.utils.JwtIssuerExtractor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestOperations;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ExternalJwtDecoder implements JwtDecoder {
    private final ConcurrentHashMap<String, JwtDecoder> decoders = new ConcurrentHashMap<>();

    public ExternalJwtDecoder(IdentityProviderRepository repository) {
        repository
                .findAll()
                .stream()
                .map(this::compileDecoder)
                .forEach(decoder -> decoders.put(decoder.getKey(), decoder.getValue()));
    }

    private Map.Entry<String, JwtDecoder> compileDecoder(IdentityProvider identityProvider) {
        final var issuerLocationUri = identityProvider.getIssuerLocationUri().toString();
        final var issuerUri = identityProvider.getIssuerUri().toString();
        final var decoder = NimbusJwtDecoder
                .withIssuerLocation(issuerLocationUri)
                .cache(new ConcurrentMapCache("jwt:key:" + identityProvider.getProviderKey().getKey()))
                .restOperations(getDefaultRestOperation())
                .build();

        decoder.setJwtValidator(customizedJwtValidator(issuerUri));

        return Map.entry(issuerUri, decoder);
    }

    private RestOperations getDefaultRestOperation() {
        final var requestFactory = new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofMillis(1000));
        requestFactory.setReadTimeout(Duration.ofMillis(1000));

        return new RestTemplate(requestFactory);
    }

    private OAuth2TokenValidator<Jwt> customizedJwtValidator(String issuerUri) {
        List<OAuth2TokenValidator<Jwt>> validators = new ArrayList<>();
        validators.add(new JwtTimestampValidator());
        validators.add(new JwtIssuerValidator(issuerUri));

        return new DelegatingOAuth2TokenValidator<>(validators);
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        final var issuer = JwtIssuerExtractor.extract(token);
        final var jwtDecoder = decoders.get(issuer);

        if (jwtDecoder == null) {
            log.debug("Failed to determine correct decoder since the issuer is unknown {}", token);
            throw new InvalidBearerTokenException("Issuer unknown");
        }

        try {
            return jwtDecoder.decode(token);
        } catch (BadJwtException failed) {
            log.debug("Failed to authenticate since the JWT was invalid {}", token);
            throw new InvalidBearerTokenException(failed.getMessage(), failed);
        } catch (JwtException failed) {
            throw new InvalidBearerTokenException(failed.getMessage(), failed);
        }
    }
}
