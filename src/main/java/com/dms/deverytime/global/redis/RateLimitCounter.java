package com.dms.deverytime.global.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class RateLimitCounter {

    private static final RedisScript<Long> INCR_WITH_TTL = RedisScript.of("""
            local n = redis.call('INCR', KEYS[1])
            if n == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[1])
            end
            return n""", Long.class);

    private static final RedisScript<Long> DECR_IF_POSITIVE = RedisScript.of("""
            local n = redis.call('GET', KEYS[1])
            if n and tonumber(n) > 0 then
                return redis.call('DECR', KEYS[1])
            end
            return 0
            """, Long.class);

    private final StringRedisTemplate redisTemplate;

    public long increment(String key, Duration ttl){
        Long count = redisTemplate.execute(INCR_WITH_TTL,
                List.of(key), String.valueOf(ttl.toSeconds()));
        return Objects.requireNonNull(count, "increment script returned null");
    }

    public void decrement(String key){
        redisTemplate.execute(DECR_IF_POSITIVE, List.of(key));
    }

    public void reset(String key){
        redisTemplate.delete(key);
    }
}
