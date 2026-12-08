package com.dms.deverytime.domain.auth.infrastructure.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmailVerificationStore {

    private static final String PREFIX = "email:";
    private static final String COOLDOWN = "cooldown:";
    private static final String REQUEST = "request:"; // 발송 요청 횟수
    private static final String CODE = "code:";
    private static final String ATTEMPT = "attempt:"; // 코드 입력 횟수
    private static final String VERIFIED = "verified:";

    private static final RedisScript<Long> INCR_WITH_TTL = RedisScript.of("""
            local n = redis.call('INCR', KEYS[1])
            if n == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[1])
            end
            return n""", Long.class);

    private static final RedisScript<Long> ISSUE_CODE = RedisScript.of("""
            redis.call('DEL', KEYS[2])
            redis.call('SET', KEYS[1], ARGV[1], 'EX', ARGV[2])
            return 1
            """, Long.class);

    private final StringRedisTemplate redisTemplate;

    private String key(String type, String email){
        return PREFIX + type + email.trim().toLowerCase(Locale.ROOT);
    }

    public void issueCode(String email, String code, Duration ttl){
        redisTemplate.execute(ISSUE_CODE,
                List.of(key(CODE, email), key(ATTEMPT, email)),
                code, String.valueOf(ttl.toSeconds()));
    }

    public Optional<String> find(String email){
        String code = redisTemplate.opsForValue().get(key(CODE, email));
        return Optional.ofNullable(code);
    }

    public boolean tryStartCooldown(String email, Duration ttl){
        Boolean started = redisTemplate.opsForValue()
                .setIfAbsent(key(COOLDOWN, email), "1", ttl);
        return Boolean.TRUE.equals(started);
    }

    public void clearCooldown(String email){
        redisTemplate.delete(key(COOLDOWN, email));
    }

    public long increaseRequestCount(String email, Duration window){
        return redisTemplate.execute(INCR_WITH_TTL,
                List.of(key(REQUEST, email)), String.valueOf(window.toSeconds()));
    }

    public long increaseAttempt(String email, Duration ttl){
        return redisTemplate.execute(INCR_WITH_TTL,
                List.of(key(ATTEMPT, email)), String.valueOf(ttl.toSeconds()));
    }

    public void markVerified(String email, Duration ttl){
        redisTemplate.opsForValue().set(key(VERIFIED, email), "1", ttl);
        redisTemplate.delete(key(CODE,  email));
        redisTemplate.delete(key(ATTEMPT, email));
    }

    public boolean isVerified(String email){
        return Boolean.TRUE.equals(redisTemplate.hasKey(key(VERIFIED, email)));
    }

    public void deleteVerified(String email){
        redisTemplate.delete(key(VERIFIED, email));
    }

}
