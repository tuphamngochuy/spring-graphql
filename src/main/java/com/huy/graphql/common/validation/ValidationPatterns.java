package com.huy.graphql.common.validation;

import java.util.regex.Pattern;

public final class ValidationPatterns {

    public static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    public static final Pattern PHONE = Pattern.compile("^\\+?[1-9]\\d{6,14}$");
    public static final Pattern OTP_CODE = Pattern.compile("^\\d{6}$");

    private ValidationPatterns() {
    }
}
