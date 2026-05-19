package com.huy.graphql.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class OtpCodeValidator implements ConstraintValidator<OtpCode, String> {

    @Override
    public boolean isValid(@Nullable String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return ValidationPatterns.OTP_CODE.matcher(value).matches();
    }
}
