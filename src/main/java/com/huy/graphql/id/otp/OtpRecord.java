package com.huy.graphql.id.otp;

import com.huy.graphql.id.entity.UserAliasType;

import java.time.Instant;
import java.util.UUID;

public record OtpRecord(
        UUID userId,
        UserAliasType aliasType,
        String aliasValue,
        String codeHash,
        int attempts,
        Instant expiresAt
) {
    public OtpRecord withAttempts(int next) {
        return new OtpRecord(userId, aliasType, aliasValue, codeHash, next, expiresAt);
    }
}
