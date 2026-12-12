package com.dms.deverytime.domain.auth.infrastructure.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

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

    private static final RedisScript<Long> DECR_IF_POSITIVE = RedisScript.of("""
            local n = redis.call('GET', KEYS[1])
            if n and tonumber(n) > 0 then
                return redis.call('DECR', KEYS[1])
            end
            return 0
            """, Long.class);

    private static final RedisScript<Long> ISSUE_CODE = RedisScript.of("""
            redis.call('DEL', KEYS[2])
            redis.call('SET', KEYS[1], ARGV[1], 'EX', ARGV[2])
            return 1
            """, Long.class);

    private static final RedisScript<Long> VERIFY_AND_COMPLETE = RedisScript.of("""
            local saved = redis.call('GET', KEYS[1])
            if not saved then
                return 0
            end
            
            local n = redis.call('INCR', KEYS[2])
            if n == 1 then
                redis.call('EXPIRE', KEYS[2], ARGV[3])
            end
            
            if n > tonumber(ARGV[2]) then
                return -1
            end
            
            if saved ~= ARGV[1] then
                return -2
            end
            
            redis.call('SET', KEYS[3], '1', 'EX', ARGV[4])
            redis.call('DEL', KEYS[1], KEYS[2])
            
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

    public void decreaseRequestCount(String email){
        redisTemplate.execute(DECR_IF_POSITIVE, List.of(key(REQUEST, email)));
    }

    public long verifyAndComplete(String email, String inputCode, int maxAttempts,
                                  Duration attemptsTtl, Duration verifiedTtl) {
        Long result = redisTemplate.execute(
                VERIFY_AND_COMPLETE,
                List.of(key(CODE, email), key(ATTEMPT, email), key(VERIFIED, email)),
                inputCode, String.valueOf(maxAttempts),
                String.valueOf(attemptsTtl.toSeconds()), String.valueOf(verifiedTtl.toSeconds())
        );
        return Objects.requireNonNull(result, "verifyAndComplete script returned null");
    }

    public boolean isVerified(String email){
        return Boolean.TRUE.equals(redisTemplate.hasKey(key(VERIFIED, email)));
    }

}
