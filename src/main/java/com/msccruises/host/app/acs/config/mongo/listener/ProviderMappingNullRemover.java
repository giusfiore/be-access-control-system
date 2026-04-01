package com.msccruises.host.app.acs.config.mongo.listener;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ProviderMappingNullRemover extends AbstractMongoEventListener<User> {
    @Override
    public void onBeforeConvert(BeforeConvertEvent<User> event) {
        super.onBeforeConvert(event);
        final var entity = event.getSource();

        final var cleanedProviderMapping = entity
                .getProviderMapping()
                .stream()
                .filter(providerMapping -> clean(entity.getId(), providerMapping))
                .collect(Collectors.toSet());

        entity.setProviderMapping(cleanedProviderMapping);
    }

    private boolean clean(UUID id, @Nullable ProviderMapping providerMapping) {
        if (providerMapping != null)
            return true;

        log.warn("Provider mapping null found for user with id: {}", id);
        return false;
    }
}
