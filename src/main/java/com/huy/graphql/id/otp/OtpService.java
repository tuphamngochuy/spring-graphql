package com.huy.graphql.id.otp;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.huy.graphql.common.security.SecurityUtils;
import com.huy.graphql.common.security.token.OtpTokenClaims;
import com.huy.graphql.common.security.token.OtpTokenPair;
import com.huy.graphql.common.security.token.ITokenService;
import com.huy.graphql.id.entity.UserAliasType;
import com.huy.graphql.id.repository.IOtpRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OtpService {

    private static final Duration TTL = Duration.ofMinutes(5);
    private static final int CODE_LENGTH = 6;

    private final IOtpRepository otpRepository;
    private final ITokenService tokenService;
    private final SecureRandom random = new SecureRandom();

    public IssuedOtp issue(UUID userId, UserAliasType aliasType, String aliasValue) {
        String code = generateCode();
        String codeHash = SecurityUtils.hashPassword(code, aliasValue);
        String otpKey = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(TTL);

        OtpRecord otpRecord = new OtpRecord(userId, aliasType, aliasValue, codeHash, 0, expiresAt);
        otpRepository.save(otpKey, otpRecord, TTL);

        OtpTokenPair tokens = tokenService.issueOtpTokens(
                new OtpTokenClaims(userId, aliasType.name(), aliasValue, otpKey)
        );

        return new IssuedOtp(tokens, code, aliasType, aliasValue);
    }

    private String generateCode() {
        int max = (int) Math.pow(10, CODE_LENGTH);
        return String.format("%0" + CODE_LENGTH + "d", random.nextInt(max));
    }
}
