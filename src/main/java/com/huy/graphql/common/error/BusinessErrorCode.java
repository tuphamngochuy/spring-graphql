package com.huy.graphql.common.error;

public enum BusinessErrorCode implements IErrorDefinition {
    INVALID_INPUT(400, 400001, "Invalid input"),
    OTP_INVALID(400, 400002, "Invalid or expired OTP"),
    UNAUTHORIZED(401, 401001, "Unauthorized"),
    INVALID_CREDENTIALS(401, 401002, "Invalid username or password"),
    ACCOUNT_INACTIVE(403, 403002, "Account is not yet verified"),
    FORBIDDEN(403, 403001, "Forbidden"),
    NOT_FOUND(404, 404000, "Resource not found"),
    USER_NOT_FOUND(404, 404001, "User not found"),
    USERNAME_TAKEN(409, 409001, "Username is already taken"),
    ALIAS_TAKEN(409, 409002, "Alias is already taken");

    private final int httpStatus;
    private final int customCode;
    private final String message;

    BusinessErrorCode(int httpStatus, int customCode, String message) {
        this.httpStatus = httpStatus;
        this.customCode = customCode;
        this.message = message;
    }

    @Override
    public int httpStatus() {
        return httpStatus;
    }

    @Override
    public int customCode() {
        return customCode;
    }

    @Override
    public String message() {
        return message;
    }
}
