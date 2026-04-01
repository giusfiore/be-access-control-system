package com.msccruises.host.app.acs.config.redis.properties;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "host-app.cache")
public class RedisCacheProperties {
    /**
     * List of dynamic cache that should be created
     */
    private List<CacheConfig> caches;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class CacheConfig {
        /**
         * The key of the cache. This field must not be null.
         */
        @NotNull
        private String name;

        /**
         * The time to live of the cache. the default value is 1 hour (PT1H).
         */
        private Duration ttl = Duration.ofHours(1);

        /**
         * The full qualified name of the class that should be used as the value of the cache. This field must not be null.
         */
        @NotNull
        private String classFqn;
    }
}
