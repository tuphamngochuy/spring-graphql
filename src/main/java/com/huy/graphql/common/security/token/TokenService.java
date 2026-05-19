package com.huy.graphql.common.security.token;

import com.huy.graphql.common.error.BusinessError;
import com.huy.graphql.common.error.BusinessErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class TokenService implements ITokenService {

    private static final String TYPE_OTP = "otp";
    private static final String TYPE_OTP_REFRESH = "otp-refresh";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private static final String CLAIM_ALIAS_TYPE = "aliasType";
    private static final String CLAIM_ALIAS_VALUE = "aliasValue";
    private static final String CLAIM_TYPE = "typ";

    private final SecretKey signingKey;
    private final Duration otpTtl;
    private final Duration refreshOtpTtl;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public TokenService(TokenProperties properties) {
        this.signingKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.otpTtl = properties.otpTtl();
        this.refreshOtpTtl = properties.refreshOtpTtl();
        this.accessTtl = properties.accessTtl();
        this.refreshTtl = properties.refreshTtl();
    }

    @Override
    public OtpTokenPair issueOtpTokens(OtpTokenClaims claims) {
        Instant now = Instant.now();
        Instant otpExpiresAt = now.plus(otpTtl);
        Instant refreshExpiresAt = now.plus(refreshOtpTtl);

        String otpToken = buildOtpToken(claims, TYPE_OTP, now, otpExpiresAt);
        String refreshOtpToken = buildOtpToken(claims, TYPE_OTP_REFRESH, now, refreshExpiresAt);

        return new OtpTokenPair(otpToken, refreshOtpToken, otpExpiresAt, refreshExpiresAt);
    }

    @Override
    public OtpTokenClaims parseOtpToken(String token) {
        return parseOtp(token, TYPE_OTP);
    }

    @Override
    public OtpTokenClaims parseRefreshOtpToken(String token) {
        return parseOtp(token, TYPE_OTP_REFRESH);
    }

    @Override
    public AuthTokenPair issueAuthTokens(UUID userId) {
        Instant now = Instant.now();
        Instant accessExpiresAt = now.plus(accessTtl);
        Instant refreshExpiresAt = now.plus(refreshTtl);

        String accessToken = buildAuthToken(userId, TYPE_ACCESS, now, accessExpiresAt);
        String refreshToken = buildAuthToken(userId, TYPE_REFRESH, now, refreshExpiresAt);

        return new AuthTokenPair(accessToken, refreshToken, accessExpiresAt, refreshExpiresAt);
    }

    @Override
    public UUID parseAccessToken(String token) {
        return parseAuth(token, TYPE_ACCESS);
    }

    @Override
    public UUID parseRefreshToken(String token) {
        return parseAuth(token, TYPE_REFRESH);
    }

    private String buildOtpToken(OtpTokenClaims claims, String type, Instant issuedAt, Instant expiresAt) {
        return Jwts.builder()
                .subject(claims.userId().toString())
                .id(claims.otpKey())
                .claim(CLAIM_ALIAS_TYPE, claims.aliasType())
                .claim(CLAIM_ALIAS_VALUE, claims.aliasValue())
                .claim(CLAIM_TYPE, type)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    private String buildAuthToken(UUID userId, String type, Instant issuedAt, Instant expiresAt) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim(CLAIM_TYPE, type)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    private OtpTokenClaims parseOtp(String token, String expectedType) {
        Claims claims = parseClaims(token, expectedType);
        return new OtpTokenClaims(
                UUID.fromString(claims.getSubject()),
                claims.get(CLAIM_ALIAS_TYPE, String.class),
                claims.get(CLAIM_ALIAS_VALUE, String.class),
                claims.getId()
        );
    }

    private UUID parseAuth(String token, String expectedType) {
        Claims claims = parseClaims(token, expectedType);
        return UUID.fromString(claims.getSubject());
    }

    private Claims parseClaims(String token, String expectedType) {
        Claims claims;
        try {
            claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException jwtException) {
            throw new BusinessError(BusinessErrorCode.UNAUTHORIZED, "Invalid token", jwtException);
        }

        String actualType = claims.get(CLAIM_TYPE, String.class);
        if (!expectedType.equals(actualType)) {
            throw new BusinessError(BusinessErrorCode.UNAUTHORIZED, "Token type mismatch");
        }
        return claims;
    }
}
