package com.huy.graphql.id.otp;

import com.huy.graphql.id.entity.UserAliasType;

public interface IOtpSender {

    UserAliasType channel();

    void send(String aliasValue, String code);
}
