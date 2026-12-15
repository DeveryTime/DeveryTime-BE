package com.dms.deverytime.domain.auth.service;

import com.dms.deverytime.domain.auth.dto.request.LoginRequest;
import com.dms.deverytime.domain.auth.dto.response.TokenResponse;
import com.dms.deverytime.domain.auth.infrastructure.redis.LoginAttemptStore;
import com.dms.deverytime.domain.auth.infrastructure.redis.RefreshTokenStore;
import com.dms.deverytime.domain.user.entity.User;
import com.dms.deverytime.domain.user.repository.UserRepository;
import com.dms.deverytime.global.exception.DeveryTimeException;
import com.dms.deverytime.global.exception.ErrorCode;
import com.dms.deverytime.global.security.jwt.JwtProvider;
import com.dms.deverytime.global.security.jwt.RefreshTokenHasher;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LoginService {

    private static final int MAX_ATTEMPTS = 10;
    private static final Duration ATTEMPT_TTL = Duration.ofMinutes(10);
    // 프론트가 버셀 서버를 거쳐 요청해 사용자 ip를 구분할 수 없어 주석 처리
    // private static final int MAX_IP_FAILS = 100;
    // private static final Duration IP_FAIL_TTL = Duration.ofHours(1);

    private final RefreshTokenStore refreshTokenStore;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RefreshTokenHasher refreshTokenHasher;
    private final LoginAttemptStore loginAttemptStore;

    public TokenResponse login(LoginRequest request, String clientIp){

        // long ipFails = loginAttemptStore.increaseIpFail(clientIp, IP_FAIL_TTL);
        // if (ipFails > MAX_IP_FAILS) throw new DeveryTimeException(ErrorCode.LOGIN_ATTEMPT_EXCEEDED);

        long attempts = loginAttemptStore.increaseAttempt(request.email(), ATTEMPT_TTL);
        if (attempts > MAX_ATTEMPTS) throw new DeveryTimeException(ErrorCode.LOGIN_ATTEMPT_EXCEEDED);

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new DeveryTimeException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash()))
            throw new DeveryTimeException(ErrorCode.INVALID_CREDENTIALS);

        try {
            // loginAttemptStore.decreaseIpFail(clientIp);
            loginAttemptStore.clearAttempt(request.email());
        } catch (RuntimeException e) {
            log.warn("로그인 성공 후 시도 횟수 정리 실패", e);
        }

        String accessToken = jwtProvider.generateAccessToken(user.getId());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId());

        String refreshTokenHash = refreshTokenHasher.hash(refreshToken);

        refreshTokenStore.save(refreshTokenHash, user.getId(),
                jwtProvider.getRemainingTime(refreshToken));

        return TokenResponse.of(accessToken, refreshToken);
    }
}
