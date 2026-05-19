package com.huy.graphql.common.error;

import java.time.Instant;

public record ErrorResponse(
        int customCode,
        String name,
        String message,
        Instant timestamp
) {
    public static ErrorResponse of(IErrorDefinition def, String message) {
        return new ErrorResponse(def.customCode(), def.name(), message, Instant.now());
    }
}
