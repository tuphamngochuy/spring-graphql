package com.huy.graphql.common.security.token;

import java.util.UUID;

public interface ITokenService {

    OtpTokenPair issueOtpTokens(OtpTokenClaims claims);

    OtpTokenClaims parseOtpToken(String token);

    OtpTokenClaims parseRefreshOtpToken(String token);

    AuthTokenPair issueAuthTokens(UUID userId);

    UUID parseAccessToken(String token);

    UUID parseRefreshToken(String token);
}
