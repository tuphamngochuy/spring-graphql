package com.huy.graphql.common.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessError.class)
    public ResponseEntity<ErrorResponse> handleBusinessError(BusinessError ex) {
        BusinessErrorCode code = ex.getCode();
        log.warn("Business error [{}] {}: {}", code.customCode(), code.name(), ex.getMessage());
        return ResponseEntity
                .status(code.httpStatus())
                .body(ErrorResponse.of(code, ex.getMessage()));
    }

    @ExceptionHandler(TechnicalError.class)
    public ResponseEntity<ErrorResponse> handleTechnicalError(TechnicalError ex) {
        TechnicalErrorCode code = ex.getCode();
        log.error("Technical error [{}] {}: {}", code.customCode(), code.name(), ex.getMessage(), ex);
        return ResponseEntity
                .status(code.httpStatus())
                .body(ErrorResponse.of(code, ex.getMessage()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex) {
        BusinessErrorCode code = BusinessErrorCode.NOT_FOUND;
        log.debug("Static resource not found: {}", ex.getResourcePath());
        return ResponseEntity
                .status(code.httpStatus())
                .body(ErrorResponse.of(code, "Resource not found"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        BusinessErrorCode code = BusinessErrorCode.INVALID_INPUT;
        log.warn("Malformed request body: {}", ex.getMostSpecificCause().getMessage());
        return ResponseEntity
                .status(code.httpStatus())
                .body(ErrorResponse.of(code, "Malformed request body"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        TechnicalErrorCode code = TechnicalErrorCode.INTERNAL_ERROR;
        log.error("Unhandled exception", ex);
        return ResponseEntity
                .status(code.httpStatus())
                .body(ErrorResponse.of(code, code.message()));
    }
}
