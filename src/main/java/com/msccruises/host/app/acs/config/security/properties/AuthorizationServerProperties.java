package com.msccruises.host.app.acs.config.security.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Getter
@Setter
@ConfigurationProperties(prefix = "host-app.authorization-server.jwk")
public class AuthorizationServerProperties {
    /**
     * The key id.
     */
    private String keyId;

    /**
     * The public key.
     */
    private String publicKey;

    /**
     * The private key.
     */
    private String privateKey;

    /**
     * The algorithm used for the key
     */
    private String keyAlgorithm;

    /**
     * The algorithm used for the signature
     */
    private String signatureAlgorithm;

    /**
     * The curve used for the key
     */
    private String curve;

    /**
     * The internal token duration.
     */
    private Duration tokenDuration = Duration.ofMinutes(5);
}
