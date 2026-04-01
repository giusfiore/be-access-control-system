package com.msccruises.host.app.acs.config.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.msccruises.host.app.acs.config.redis.properties.RedisCacheProperties;
import com.msccruises.host.app.acs.services.account.cache.AccountVerificationInfo;
import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableConfigurationProperties(RedisCacheProperties.class)
public class RedisConfig {

    @Bean
    public RedisTemplate<String, UserLocationInfo> authorsRedisTemplate(RedisConnectionFactory redisConnectionFactory,
                                                                        ObjectMapper objectMapper) {
        final var template = new RedisTemplate<String, UserLocationInfo>();

        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new Jackson2JsonRedisSerializer<>(objectMapper, UserLocationInfo.class));
        return template;
    }

    @Bean
    public RedisTemplate<String, AccountVerificationInfo> verificationRedisTemplate(RedisConnectionFactory redisConnectionFactory,
                                                                                    ObjectMapper objectMapper) {
        final var template = new RedisTemplate<String, AccountVerificationInfo>();

        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new Jackson2JsonRedisSerializer<>(objectMapper, AccountVerificationInfo.class));
        return template;
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer(
            RedisCacheProperties cacheProperties,
            ObjectMapper objectMapper) {
        return builder -> {
            builder.disableCreateOnMissingCache();

            final var caches = cacheProperties.getCaches();
            for (final var config : caches) {
                final var key = config.getName();

                try {
                    final var type = Class.forName(config.getClassFqn());
                    final var valueSerializer = RedisSerializationContext
                            .SerializationPair
                            .fromSerializer(
                                    new Jackson2JsonRedisSerializer<>(
                                            objectMapper,
                                            type));

                    final var stringRedisSerializer = RedisSerializationContext
                            .SerializationPair
                            .fromSerializer(new StringRedisSerializer());

                    builder.withCacheConfiguration(key, RedisCacheConfiguration
                            .defaultCacheConfig()
                            .computePrefixWith(cacheName -> "host-app:acs:" + cacheName + ":")
                            .serializeValuesWith(valueSerializer)
                            .serializeKeysWith(stringRedisSerializer)
                            .entryTtl(config.getTtl()));
                } catch (ClassNotFoundException e) {
                    throw new BeanCreationException("Cache cannot be initialized because specified class cannot be found", e);
                }
            }
        };
    }
}
