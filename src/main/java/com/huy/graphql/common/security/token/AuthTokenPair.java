package com.huy.graphql.common.security.token;

import java.time.Instant;

public record AuthTokenPair(
        String accessToken,
        String refreshToken,
        Instant expiresAt,
        Instant refreshExpiresAt
) {
}
