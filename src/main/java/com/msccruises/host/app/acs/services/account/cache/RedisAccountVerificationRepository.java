package com.msccruises.host.app.acs.services.account.cache;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
@Repository
@AllArgsConstructor
public class RedisAccountVerificationRepository implements AccountVerificationRepository{
    public static final String ACCOUNT_VERIFICATION_KEY = "acs:account:%s:verification";

    private final RedisTemplate<String, AccountVerificationInfo> redisTemplate;

    @Override
    public Optional<AccountVerificationInfo> get(UUID uiUser) {
        final String key = String.format(ACCOUNT_VERIFICATION_KEY, uiUser);

        final var info = redisTemplate
                .opsForValue()
                .get(key);

        return Optional.ofNullable(info);
    }

    @Override
    public void save(UUID uiUser,
                     AccountVerificationInfo accountVerificationInfo) {

        final String key = String.format(ACCOUNT_VERIFICATION_KEY, uiUser);
        redisTemplate
                .opsForValue()
                .set(key, accountVerificationInfo);

        redisTemplate
                .expire(key, Duration.ofHours(10));
    }

    @Override
    public void update(
            UUID uiUser,
            Function<AccountVerificationInfo, AccountVerificationInfo> mappingFunction){
        this.get(uiUser)
                .map(mappingFunction)
                .ifPresent(info -> this.save(uiUser, info));
    }

    @Override
    public void updateOrCreate(
            UUID uiUser,
            Function<AccountVerificationInfo, AccountVerificationInfo> mappingFunction,
            Supplier<AccountVerificationInfo> defaultSupplier){
        final var info = this.get(uiUser)
                .map(mappingFunction)
                .orElseGet(defaultSupplier);

        this.save(uiUser, info);

    }

    @Override
    public void consumeToken(UUID uiUser) {
        this.update(uiUser, x -> {
            x.getVerificationCodeBucket()
                    .consumeToken();
            return x;
        });
    }
}
