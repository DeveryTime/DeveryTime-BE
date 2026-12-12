package com.dms.deverytime.domain.auth.service;

import com.dms.deverytime.domain.auth.dto.request.LogoutRequest;
import com.dms.deverytime.domain.auth.infrastructure.redis.RefreshTokenStore;
import com.dms.deverytime.global.exception.DeveryTimeException;
import com.dms.deverytime.global.exception.ErrorCode;
import com.dms.deverytime.global.security.jwt.JwtProvider;
import com.dms.deverytime.global.security.jwt.RefreshTokenHasher;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class LogoutService {

    private final JwtProvider jwtProvider;
    private final RefreshTokenHasher refreshTokenHasher;
    private final RefreshTokenStore refreshTokenStore;

    public void logout(LogoutRequest request, Long userId){

        jwtProvider.validateRefreshToken(request.refreshToken());

        String refreshTokenHash = refreshTokenHasher.hash(request.refreshToken());

        Long savedUserId = refreshTokenStore.find(refreshTokenHash)
                .orElseThrow(() -> new DeveryTimeException(ErrorCode.TOKEN_INVALID));

        if (!savedUserId.equals(userId))
            throw new DeveryTimeException(ErrorCode.TOKEN_INVALID);

        refreshTokenStore.delete(refreshTokenHash);
    }
}
