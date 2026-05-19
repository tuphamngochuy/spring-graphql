package com.huy.graphql.common.error;

public class TechnicalError extends RuntimeException {

    private final TechnicalErrorCode code;

    public TechnicalError(TechnicalErrorCode code) {
        super(code.message());
        this.code = code;
    }

    public TechnicalError(TechnicalErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public TechnicalError(TechnicalErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public TechnicalErrorCode getCode() {
        return code;
    }
}
