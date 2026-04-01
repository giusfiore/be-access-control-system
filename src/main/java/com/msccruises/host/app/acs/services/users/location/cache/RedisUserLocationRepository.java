package com.msccruises.host.app.acs.services.users.location.cache;

import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import io.lettuce.core.RedisException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Slf4j
@Repository
@AllArgsConstructor
public class RedisUserLocationRepository implements UserLocationRepository {
    public static final String USER_LOCATION_KEY = "acs:users:%s:location";

    private final RedisTemplate<String, UserLocationInfo> redisTemplate;

    @Nullable
    @Override
    public UserLocationInfo get(UUID uiUser) {
        final String key = String.format(USER_LOCATION_KEY, uiUser);
        try {

            return redisTemplate.opsForValue().get(key);
        } catch (RedisException e) {
            log.error("Cannot communicate with redis", e);
            return null;
        }
    }

    @Override
    public void save(UUID uiUser, UserLocationInfo userLocationInfo) {
        final String key = String.format(USER_LOCATION_KEY, uiUser);
        try {
            redisTemplate.opsForValue().set(key, userLocationInfo);
            redisTemplate.expire(key, userLocationInfo.getExpire());
        } catch (RedisException e) {
            log.error("Cannot communicate with redis", e);
        }
    }
}
