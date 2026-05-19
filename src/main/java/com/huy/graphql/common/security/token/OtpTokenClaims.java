package com.huy.graphql.common.security.token;

import java.util.UUID;

public record OtpTokenClaims(
        UUID userId,
        String aliasType,
        String aliasValue,
        String otpKey
) {
}
