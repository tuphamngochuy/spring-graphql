package com.huy.graphql.id.graphql;

import com.huy.graphql.common.error.BusinessError;
import com.huy.graphql.common.error.BusinessErrorCode;
import com.huy.graphql.common.graphql.OtpHeaderInterceptor;
import com.huy.graphql.common.security.token.AuthTokenPair;
import com.huy.graphql.common.security.token.OtpTokenPair;
import com.huy.graphql.id.entity.User;
import com.huy.graphql.id.service.ConfirmSignInRequest;
import com.huy.graphql.id.service.ConfirmSignUpRequest;
import com.huy.graphql.id.service.SignInRequest;
import com.huy.graphql.id.service.SignUpRequest;
import com.huy.graphql.id.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.ContextValue;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @QueryMapping
    public User me(
            @ContextValue(name = OtpHeaderInterceptor.ACCESS_TOKEN_CONTEXT_KEY, required = false) @Nullable String accessToken
    ) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new BusinessError(BusinessErrorCode.UNAUTHORIZED, "Missing X-Authorization header");
        }
        return userService.getMe(accessToken);
    }

    @MutationMapping
    public OtpTokenPair signUp(@Argument @Valid SignUpRequest input) {
        return userService.signUp(input);
    }

    @MutationMapping
    public OtpTokenPair signIn(@Argument @Valid SignInRequest input) {
        return userService.signIn(input);
    }

    @MutationMapping
    public AuthTokenPair confirmSignUp(
            @ContextValue(name = OtpHeaderInterceptor.ACCESS_TOKEN_CONTEXT_KEY, required = false) @Nullable String otpToken,
            @Argument @Valid ConfirmSignUpRequest input
    ) {
        if (otpToken == null || otpToken.isBlank()) {
            throw new BusinessError(BusinessErrorCode.UNAUTHORIZED, "Missing X-Authorization header");
        }
        return userService.confirmSignUp(otpToken, input);
    }

    @MutationMapping
    public AuthTokenPair confirmSignIn(
            @ContextValue(name = OtpHeaderInterceptor.ACCESS_TOKEN_CONTEXT_KEY, required = false) @Nullable String otpToken,
            @Argument @Valid ConfirmSignInRequest input
    ) {
        if (otpToken == null || otpToken.isBlank()) {
            throw new BusinessError(BusinessErrorCode.UNAUTHORIZED, "Missing X-Authorization header");
        }
        return userService.confirmSignIn(otpToken, input);
    }
}
