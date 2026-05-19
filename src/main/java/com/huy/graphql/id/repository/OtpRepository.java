package com.huy.graphql.id.repository;

import java.time.Duration;
import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import com.huy.graphql.common.error.TechnicalError;
import com.huy.graphql.common.error.TechnicalErrorCode;
import com.huy.graphql.id.otp.OtpRecord;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Repository
@RequiredArgsConstructor
public class OtpRepository implements IOtpRepository {

    private static final String KEY_PREFIX = "otp:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Override
    public void save(String token, OtpRecord otpRecord, Duration ttl) {
        redis.opsForValue().set(key(token), serialize(otpRecord), ttl);
    }

    @Override
    public Optional<OtpRecord> findByTokenKey(String token) {
        String raw = redis.opsForValue().get(key(token));
        if (raw == null) {
            return Optional.empty();
        }
        return Optional.of(deserialize(raw));
    }

    @Override
    public void deleteByToken(String token) {
        redis.delete(key(token));
    }

    private String key(String token) {
        return KEY_PREFIX + token;
    }

    private String serialize(OtpRecord otpRecord) {
        try {
            return objectMapper.writeValueAsString(otpRecord);
        } catch (JacksonException jacksonException) {
            throw new TechnicalError(TechnicalErrorCode.INTERNAL_ERROR, "Failed to serialize OTP", jacksonException);
        }
    }

    private OtpRecord deserialize(String raw) {
        try {
            return objectMapper.readValue(raw, OtpRecord.class);
        } catch (JacksonException jacksonException) {
            throw new TechnicalError(TechnicalErrorCode.INTERNAL_ERROR, "Failed to deserialize OTP", jacksonException);
        }
    }
}
