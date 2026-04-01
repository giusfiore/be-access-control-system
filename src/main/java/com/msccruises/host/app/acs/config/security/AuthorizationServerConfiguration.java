package com.msccruises.host.app.acs.config.security;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.security.properties.AuthorizationServerProperties;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.security.provider.delegate.DelegateAuthorizationProvider;
import com.msccruises.host.app.acs.security.provider.delegate.impl.DefaultDelegateAuthorizationProvider;
import com.msccruises.host.app.acs.security.provider.delegate.mapping.SecurityProviderMapper;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.grants.GrantResolver;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.group.GroupResolver;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.scope.ScopeResolver;
import com.msccruises.host.app.acs.security.provider.token.CustomTokenCustomizer;
import com.msccruises.host.app.acs.security.provider.token.customizer.ClientSpecificTokenCustomizer;
import com.msccruises.host.app.acs.services.users.UserSelfGrantsService;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.AllArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;

import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;
import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Configuration
@AllArgsConstructor
@EnableConfigurationProperties(AuthorizationServerProperties.class)
public class AuthorizationServerConfiguration {
    @Bean
    public JWKSource<SecurityContext> jwkSource(AuthorizationServerProperties authorizationServerProperties)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        final var keyId = authorizationServerProperties.getKeyId();
        final var publicKeyPEM = authorizationServerProperties.getPublicKey();
        final var privateKeyPEM = authorizationServerProperties.getPrivateKey();
        final var keyAlgorithm = authorizationServerProperties.getKeyAlgorithm();
        final var curve = authorizationServerProperties.getCurve();

        final var keyFactory = KeyFactory.getInstance(keyAlgorithm);

        // Convert PEM to ECPublicKey
        final var publicKeyBytes = cleanUpKey(publicKeyPEM);
        final var publicKeySpec = new X509EncodedKeySpec(publicKeyBytes, keyAlgorithm);
        final var publicKey = (ECPublicKey) keyFactory.generatePublic(publicKeySpec);

        // Convert PEM to ECPrivateKey
        byte[] privateKeyBytes = cleanUpKey(privateKeyPEM);
        final var privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes, keyAlgorithm);
        final var privateKey = (ECPrivateKey) keyFactory.generatePrivate(privateKeySpec);

        final var ecJWK = new ECKey
                .Builder(new Curve(curve), publicKey)
                .privateKey(privateKey)
                .keyUse(KeyUse.SIGNATURE)
                .keyID(keyId)
                .build();

        final var jwkSet = new JWKSet(ecJWK);

        return new ImmutableJWKSet<>(jwkSet);
    }

    private byte[] cleanUpKey(String key) {
        final var decodedKeyByte = Base64.getDecoder().decode(key);
        var decodedKeyString = new String(decodedKeyByte)
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(decodedKeyString);
    }

    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public JwtGenerator jwtGenerator(AuthorizationServerProperties properties,
                                     JwtEncoder encoder,
                                     List<ClientSpecificTokenCustomizer> clientSpecificTokenCustomizers) {
        final var signatureAlgorithmName = properties.getSignatureAlgorithm();
        final var signatureAlgorithm = SignatureAlgorithm.from(signatureAlgorithmName);
        final var jwtGenerator = new JwtGenerator(encoder);
        final var userTokenCustomizer = new CustomTokenCustomizer(clientSpecificTokenCustomizers, signatureAlgorithm, properties.getTokenDuration());

        jwtGenerator.setJwtCustomizer(userTokenCustomizer);

        return jwtGenerator;
    }

    @Bean
    public DelegateAuthorizationProvider contemporaryDefaultDelegateAuthorizationProvider(
            UserRepository userRepository,
            GroupResolver groupResolver,
            CrewProxy crewProxy,
            ScopeResolver scopeResolver,
            GrantResolver grantResolver,
            SecurityProviderMapper securityProviderMapper,
            UserSelfGrantsService selfGrantsService) {
        return new DefaultDelegateAuthorizationProvider(
                userRepository,
                groupResolver,
                crewProxy,
                scopeResolver,
                grantResolver,
                securityProviderMapper,
                selfGrantsService,
                CONTEMPORARY_UI);
    }

    @Bean
    public DelegateAuthorizationProvider exploraDefaultDelegateAuthorizationProvider(
            UserRepository userRepository,
            GroupResolver groupResolver,
            CrewProxy crewProxy,
            ScopeResolver scopeResolver,
            GrantResolver grantResolver,
            SecurityProviderMapper securityProviderMapper,
            UserSelfGrantsService selfGrantsService) {
        return new DefaultDelegateAuthorizationProvider(
                userRepository,
                groupResolver,
                crewProxy,
                scopeResolver,
                grantResolver,
                securityProviderMapper,
                selfGrantsService,
                EXPLORA_UI);
    }
}
