package com.huy.graphql.id.repository;

import java.time.Duration;
import java.util.Optional;

import com.huy.graphql.id.otp.OtpRecord;

public interface IOtpRepository {

    void save(String token, OtpRecord otpRecord, Duration ttl);

    Optional<OtpRecord> findByTokenKey(String token);

    void deleteByToken(String token);
}
