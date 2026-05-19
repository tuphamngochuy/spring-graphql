package com.huy.graphql.id.otp;

import com.huy.graphql.common.security.token.OtpTokenPair;
import com.huy.graphql.id.entity.UserAliasType;

public record IssuedOtp(
        OtpTokenPair tokens,
        String code,
        UserAliasType aliasType,
        String aliasValue
) {
}
