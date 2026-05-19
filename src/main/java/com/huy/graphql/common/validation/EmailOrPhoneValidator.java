package com.huy.graphql.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class EmailOrPhoneValidator implements ConstraintValidator<EmailOrPhone, String> {

    @Override
    public boolean isValid(@Nullable String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return isEmail(value) || isPhone(value);
    }

    public static boolean isEmail(String value) {
        return ValidationPatterns.EMAIL.matcher(value).matches();
    }

    public static boolean isPhone(String value) {
        return ValidationPatterns.PHONE.matcher(value).matches();
    }
}
