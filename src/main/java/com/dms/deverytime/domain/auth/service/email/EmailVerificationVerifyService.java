package com.dms.deverytime.domain.auth.service.email;

import com.dms.deverytime.domain.auth.dto.request.VerifyEmailRequest;
import com.dms.deverytime.domain.auth.infrastructure.redis.EmailVerificationStore;
import com.dms.deverytime.global.exception.DeveryTimeException;
import com.dms.deverytime.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Duration;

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

        String savedCode = emailVerificationStore.find(email)
                .orElseThrow(() -> new DeveryTimeException(ErrorCode.VERIFICATION_CODE_EXPIRED));

        if (emailVerificationStore.increaseAttempt(email, CODE_TTL) > MAX_ATTEMPTS)
            throw new DeveryTimeException(ErrorCode.VERIFICATION_ATTEMPT_EXCEEDED);

        validateCode(savedCode, request.code());
        emailVerificationStore.markVerified(email, VERIFIED_TTL);
    }

    private void validateCode(String savedCode, String code){
        if (!savedCode.equals(code))
            throw new DeveryTimeException(ErrorCode.INVALID_VERIFICATION_CODE);
    }
}