package com.huy.graphql.id.otp;

import com.huy.graphql.id.entity.UserAliasType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class EmailOtpSender implements IOtpSender {

    private static final Logger log = LoggerFactory.getLogger(EmailOtpSender.class);

    @Override
    public UserAliasType channel() {
        return UserAliasType.EMAIL;
    }

    @Override
    public void send(String aliasValue, String code) {
        log.info("[email-stub] Would send OTP {} to {}", code, aliasValue);
    }
}
