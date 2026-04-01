package com.msccruises.host.app.acs.security.provider.token.utils;

import lombok.experimental.UtilityClass;
import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class JwtIssuerExtractor {
    private static final Pattern ISSUER_PATTERN = Pattern.compile("\"iss\":\"(.*?)\"");
    private static final String JWT_TOKEN_SPLIT_PATTERN = "\\.";

    public static String extract(@NonNull String token) {
        try {
            final String encodedPayload = token.split(JWT_TOKEN_SPLIT_PATTERN)[1];
            final String payload = new String(Base64.getDecoder().decode(encodedPayload));
            final Matcher matcher = ISSUER_PATTERN.matcher(payload);

            if (matcher.find())
                return matcher.group(1);

        } catch (Exception ex) {
            throw new InvalidBearerTokenException(ex.getMessage(), ex);
        }

        throw new InvalidBearerTokenException("Missing issuer");
    }
}
