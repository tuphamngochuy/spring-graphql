package com.huy.graphql.common.security.token;

import java.time.Instant;

public record OtpTokenPair(
        String otpToken,
        String refreshOtpToken,
        Instant expiresAt,
        Instant refreshExpiresAt
) {
}
