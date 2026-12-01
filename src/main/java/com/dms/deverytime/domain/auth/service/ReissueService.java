package com.dms.deverytime.domain.auth.service;

import com.dms.deverytime.domain.auth.dto.request.ReissueRequest;
import com.dms.deverytime.domain.auth.dto.response.TokenResponse;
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
public class ReissueService {

    private final JwtProvider jwtProvider;
    private final RefreshTokenStore refreshTokenStore;
    private final RefreshTokenHasher refreshTokenHasher;

    public TokenResponse reissue(ReissueRequest request){
        jwtProvider.validateRefreshToken(request.refreshToken());

        String savedRefreshTokenHash = refreshTokenHasher.hash(request.refreshToken());

        Long userId = refreshTokenStore.getAndDelete(savedRefreshTokenHash)
                .orElseThrow(() -> new DeveryTimeException(ErrorCode.TOKEN_INVALID));

        String accessToken = jwtProvider.generateAccessToken(userId);
        String refreshToken = jwtProvider.generateRefreshToken(userId);

        String refreshTokenHash = refreshTokenHasher.hash(refreshToken);

        refreshTokenStore.save(refreshTokenHash, userId,
                jwtProvider.getRemainingTime(refreshToken));

        return TokenResponse.of(accessToken, refreshToken);
    }
}
