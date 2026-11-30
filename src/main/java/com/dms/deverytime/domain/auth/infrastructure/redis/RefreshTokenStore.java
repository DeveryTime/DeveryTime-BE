package com.dms.deverytime.domain.auth.infrastructure.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenStore {

    private static final String PREFIX = "refresh:";

    private final StringRedisTemplate redisTemplate;

    private String key(String tokenHash){
        return PREFIX + tokenHash;
    }

    public void save(String tokenHash, Long userId, Duration ttl){
        redisTemplate.opsForValue().set(key(tokenHash), userId.toString(), ttl);
    }

    public Optional<Long> getAndDelete(String tokenHash){
        String userId = redisTemplate.opsForValue().getAndDelete(key(tokenHash));
        return Optional.ofNullable(userId).map(Long::valueOf);
    }

    public Optional<Long> find(String tokenHash){
        String userId = redisTemplate.opsForValue().get(key(tokenHash));
        return Optional.ofNullable(userId).map(Long::valueOf);
    }

    public void delete(String tokenHash){
        redisTemplate.delete(key(tokenHash));
    }
}
