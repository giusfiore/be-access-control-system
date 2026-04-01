package com.msccruises.host.app.acs.entities.policy;

import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class UserPolicyRepository {
    private final MongoTemplate mongoTemplate;

    @NonNull
    @Cacheable(cacheNames = "policy", key = "#knownPolicy")
    public UserPolicy getKnownPolicyOrDefault(@NonNull KnownPolicy knownPolicy) {
        final var userPolicy = mongoTemplate.findById(knownPolicy, UserPolicy.class);
        return userPolicy != null
                ? userPolicy
                : UserPolicy.missing();
    }
}
