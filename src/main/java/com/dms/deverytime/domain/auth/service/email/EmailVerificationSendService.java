package com.dms.deverytime.domain.auth.service.email;

import com.dms.deverytime.domain.auth.dto.request.SendEmailVerificationRequest;
import com.dms.deverytime.domain.auth.entity.EmailVerification;
import com.dms.deverytime.domain.auth.infrastructure.EmailSender;
import com.dms.deverytime.domain.auth.infrastructure.redis.EmailVerificationStore;
import com.dms.deverytime.domain.auth.repository.EmailVerificationRepository;
import com.dms.deverytime.domain.user.repository.UserRepository;
import com.dms.deverytime.global.exception.DeveryTimeException;
import com.dms.deverytime.global.exception.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class EmailVerificationSendService {

    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final Duration COOLDOWN_TTL = Duration.ofMinutes(1);
    private static final Duration REQUEST_WINDOW = Duration.ofMinutes(10);
    private static final int MAX_REQUEST = 5;

    private final SecureRandom secureRandom = new SecureRandom();
    private final EmailVerificationStore emailVerificationStore;
    private final UserRepository userRepository;
    private final EmailSender emailSender;

    public void sendEmailVerification(SendEmailVerificationRequest request){

        String email = request.email();

        if (userRepository.existsByEmail(email))
            throw new DeveryTimeException(ErrorCode.EMAIL_ALREADY_EXISTS);

        if (emailVerificationStore.isVerified(email))
            throw new DeveryTimeException(ErrorCode.EMAIL_ALREADY_EXISTS);

        if (!emailVerificationStore.tryStartCooldown(email, COOLDOWN_TTL))
            throw new DeveryTimeException(ErrorCode.EMAIL_VERIFICATION_TOO_MANY_REQUESTS);

        if (emailVerificationStore.increaseRequestCount(email, REQUEST_WINDOW) > MAX_REQUEST)
            throw new DeveryTimeException(ErrorCode.TOO_MANY_REQUESTS);

        String code = generateCode();

        try {
            emailSender.sendVerificationCode(email, code);
        } catch (MailException e) {
            emailVerificationStore.clearCooldown(email);
            throw e;
        }

        emailVerificationStore.issueCode(email, code, CODE_TTL);
    }

    private String generateCode(){
        int code = secureRandom.nextInt(1_000_000);
        return String.format("%06d", code);
    }

}