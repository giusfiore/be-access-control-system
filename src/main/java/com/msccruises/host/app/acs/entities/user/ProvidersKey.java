package com.msccruises.host.app.acs.entities.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProvidersKey {
    EXPLORA_OKTA("explora-okta"),
    CONTEMPORARY_ENTRA("contemporary-entra");

    private final String key;

    public static ProvidersKey from(String providersKey) {
        for (ProvidersKey providerKey : ProvidersKey.values())
            if (providerKey.getKey().equalsIgnoreCase(providersKey)
                || providerKey.name().equalsIgnoreCase(providersKey))
                return providerKey;

        return null;
    }
}
