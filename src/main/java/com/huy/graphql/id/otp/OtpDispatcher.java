package com.huy.graphql.id.otp;

import com.huy.graphql.common.error.BusinessError;
import com.huy.graphql.common.error.BusinessErrorCode;
import com.huy.graphql.id.entity.UserAliasType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class OtpDispatcher {

    private final Map<UserAliasType, IOtpSender> senders;

    public OtpDispatcher(List<IOtpSender> senders) {
        this.senders = senders.stream()
                .collect(Collectors.toMap(IOtpSender::channel, Function.identity()));
    }

    public void dispatch(IssuedOtp issued) {
        IOtpSender sender = senders.get(issued.aliasType());
        if (sender == null) {
            throw new BusinessError(BusinessErrorCode.INVALID_INPUT);
        }
        sender.send(issued.aliasValue(), issued.code());
    }
}
