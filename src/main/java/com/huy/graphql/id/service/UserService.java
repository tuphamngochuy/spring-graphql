package com.huy.graphql.id.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.huy.graphql.common.error.BusinessError;
import com.huy.graphql.common.error.BusinessErrorCode;
import com.huy.graphql.common.security.SecurityUtils;
import com.huy.graphql.common.security.token.AuthTokenPair;
import com.huy.graphql.common.security.token.ITokenService;
import com.huy.graphql.common.security.token.OtpTokenClaims;
import com.huy.graphql.common.security.token.OtpTokenPair;
import com.huy.graphql.common.validation.EmailOrPhoneValidator;
import com.huy.graphql.id.entity.User;
import com.huy.graphql.id.entity.UserAlias;
import com.huy.graphql.id.entity.UserAliasType;
import com.huy.graphql.id.otp.IssuedOtp;
import com.huy.graphql.id.otp.OtpDispatcher;
import com.huy.graphql.id.otp.OtpRecord;
import com.huy.graphql.id.otp.OtpService;
import com.huy.graphql.id.repository.IOtpRepository;
import com.huy.graphql.id.repository.IUserAliasRepository;
import com.huy.graphql.id.repository.IUserRepository;

import java.util.UUID;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final IUserRepository userRepository;
    private final IUserAliasRepository userAliasRepository;
    private final IOtpRepository otpRepository;
    private final OtpService otpService;
    private final OtpDispatcher otpDispatcher;
    private final ITokenService tokenService;

    @Transactional
    public OtpTokenPair signUp(SignUpRequest request) {

        boolean usernameTaken = userRepository
                .findByUsername(request.username())
                .isPresent();
        if (usernameTaken) {
            throw new BusinessError(BusinessErrorCode.USERNAME_TAKEN);
        }

        boolean aliasTaken = userAliasRepository
                .findByValue(request.username())
                .isPresent();
        if (aliasTaken) {
            throw new BusinessError(BusinessErrorCode.ALIAS_TAKEN);
        }

        UserAliasType aliasType = resolveAliasType(request.username());
        String salt = SecurityUtils.generateSalt();
        String hashedPassword = SecurityUtils.hashPassword(request.password(), salt);

        User user = new User();
        user.setUsername(request.username());
        user.setDisplayName(request.displayName());
        user.setPassword(hashedPassword);
        user.setSalt(salt);
        User savedUser = userRepository.createUser(user);

        UserAlias alias = new UserAlias();
        alias.setUser(savedUser);
        alias.setType(aliasType);
        alias.setValue(request.username());
        userAliasRepository.createUserAlias(alias);

        IssuedOtp otp = otpService.issue(savedUser.getId(), aliasType, request.username());
        otpDispatcher.dispatch(otp);

        return otp.tokens();
    }

    @Transactional
    public AuthTokenPair confirmSignUp(String otpToken, ConfirmSignUpRequest request) {
        OtpTokenClaims claims = tokenService.parseOtpToken(otpToken);

        OtpRecord otpRecord = otpRepository.findByTokenKey(claims.otpKey())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.OTP_INVALID));

        String hashedInput = SecurityUtils.hashPassword(request.code(), otpRecord.aliasValue());
        if (!hashedInput.equals(otpRecord.codeHash())) {
            throw new BusinessError(BusinessErrorCode.OTP_INVALID);
        }

        User user = userRepository.findById(claims.userId())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.USER_NOT_FOUND));
        user.setIsActive(true);

        UserAlias alias = userAliasRepository.findByValue(claims.aliasValue())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.OTP_INVALID));
        alias.setIsActive(true);
        alias.setIsVerified(true);

        otpRepository.deleteByToken(claims.otpKey());

        return tokenService.issueAuthTokens(user.getId());
    }

    @Transactional(readOnly = true)
    public User getMe(String accessToken) {
        UUID userId = tokenService.parseAccessToken(accessToken);
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.USER_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public OtpTokenPair signIn(SignInRequest request) {
        User user = userRepository
                .findByUsername(request.username())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.INVALID_CREDENTIALS));

        if (user.getPassword() == null || user.getSalt() == null) {
            throw new BusinessError(BusinessErrorCode.INVALID_CREDENTIALS);
        }

        String hashedInput = SecurityUtils.hashPassword(request.password(), user.getSalt());
        if (!hashedInput.equals(user.getPassword())) {
            throw new BusinessError(BusinessErrorCode.INVALID_CREDENTIALS);
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessError(BusinessErrorCode.ACCOUNT_INACTIVE);
        }

        UserAlias alias = userAliasRepository
                .findByValue(request.username())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.INVALID_CREDENTIALS));

        IssuedOtp otp = otpService.issue(user.getId(), alias.getType(), alias.getValue());
        otpDispatcher.dispatch(otp);

        return otp.tokens();
    }

    @Transactional
    public AuthTokenPair confirmSignIn(String otpToken, ConfirmSignInRequest request) {
        OtpTokenClaims claims = tokenService.parseOtpToken(otpToken);

        OtpRecord otpRecord = otpRepository.findByTokenKey(claims.otpKey())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.OTP_INVALID));

        String hashedInput = SecurityUtils.hashPassword(request.code(), otpRecord.aliasValue());
        if (!hashedInput.equals(otpRecord.codeHash())) {
            throw new BusinessError(BusinessErrorCode.OTP_INVALID);
        }

        User user = userRepository.findById(claims.userId())
                .orElseThrow(() -> new BusinessError(BusinessErrorCode.USER_NOT_FOUND));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessError(BusinessErrorCode.ACCOUNT_INACTIVE);
        }

        otpRepository.deleteByToken(claims.otpKey());

        return tokenService.issueAuthTokens(user.getId());
    }

    private UserAliasType resolveAliasType(String username) {
        if (EmailOrPhoneValidator.isEmail(username)) {
            return UserAliasType.EMAIL;
        }
        if (EmailOrPhoneValidator.isPhone(username)) {
            return UserAliasType.PHONE;
        }
        throw new BusinessError(BusinessErrorCode.INVALID_INPUT);
    }
}
