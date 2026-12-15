package com.dms.deverytime.domain.auth.infrastructure.redis;

import com.dms.deverytime.global.redis.RateLimitCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class LoginAttemptStore {

    private static final String PREFIX = "login:";
    private static final String FAIL = "fail:";
    // 프론트가 버셀 서버를 거쳐 요청해 사용자 ip를 구분할 수 없어 주석 처리
    // private static final String IP_FAIL = "ip_fail:";

    private final RateLimitCounter rateLimitCounter;

    private String failKey(String email){
        return PREFIX + FAIL + email.trim().toLowerCase(Locale.ROOT);
    }

    // private String ipFailKey(String ip){
    //     return PREFIX + IP_FAIL + ip;
    // }

    public long increaseAttempt(String email, Duration ttl){
        return rateLimitCounter.increment(failKey(email), ttl);
    }

    public void clearAttempt(String email){
        rateLimitCounter.reset(failKey(email));
    }

    // public long increaseIpFail(String ip, Duration ttl){
    //     return rateLimitCounter.increment(ipFailKey(ip), ttl);
    // }

    // public void decreaseIpFail(String ip){
    //     rateLimitCounter.decrement(ipFailKey(ip));
    // }

}
