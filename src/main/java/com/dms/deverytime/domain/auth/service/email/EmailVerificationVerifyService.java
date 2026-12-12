package com.dms.deverytime.domain.auth.service.email;

import com.dms.deverytime.domain.auth.dto.request.VerifyEmailRequest;
import com.dms.deverytime.domain.auth.infrastructure.redis.EmailVerificationStore;
import com.dms.deverytime.global.exception.DeveryTimeException;
import com.dms.deverytime.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationVerifyService {

    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration VERIFIED_TTL = Duration.ofMinutes(5);

    private final EmailVerificationStore emailVerificationStore;

    public void verifyEmailCode(VerifyEmailRequest request){

        String email = request.email();

        if (emailVerificationStore.isVerified(email))
            throw new DeveryTimeException(ErrorCode.EMAIL_ALREADY_VERIFIED);

        int result = Math.toIntExact(emailVerificationStore.verifyAndComplete(
                email, request.code(), MAX_ATTEMPTS, CODE_TTL, VERIFIED_TTL));

        switch (result) {
            case 1 -> { }
            case 0 -> throw new DeveryTimeException(ErrorCode.VERIFICATION_CODE_EXPIRED);
            case -1 -> throw new DeveryTimeException(ErrorCode.VERIFICATION_ATTEMPT_EXCEEDED);
            case -2 -> throw new DeveryTimeException(ErrorCode.INVALID_VERIFICATION_CODE);
            default -> {
                log.error("Unexpected verify result: {}", result);
                throw new DeveryTimeException(ErrorCode.INTERNAL_SERVER_ERROR);
            }
        }
    }
}