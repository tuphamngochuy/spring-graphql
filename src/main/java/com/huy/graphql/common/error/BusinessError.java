package com.huy.graphql.common.error;

public class BusinessError extends RuntimeException {

    private final BusinessErrorCode code;

    public BusinessError(BusinessErrorCode code) {
        super(code.message());
        this.code = code;
    }

    public BusinessError(BusinessErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessError(BusinessErrorCode code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public BusinessErrorCode getCode() {
        return code;
    }
}
