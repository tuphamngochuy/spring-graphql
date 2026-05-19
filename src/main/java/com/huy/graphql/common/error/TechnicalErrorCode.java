package com.huy.graphql.common.error;

public enum TechnicalErrorCode implements IErrorDefinition {
    INTERNAL_ERROR(500, 500000, "Internal server error"),
    HASH_ALGORITHM_MISSING(500, 500001, "Hash algorithm not available"),
    EXTERNAL_SERVICE_FAILURE(502, 502001, "External service failure"),
    DATABASE_UNAVAILABLE(503, 503001, "Database unavailable"),
    TIMEOUT(504, 504001, "Operation timed out");

    private final int httpStatus;
    private final int customCode;
    private final String message;

    TechnicalErrorCode(int httpStatus, int customCode, String message) {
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
