package com.huy.graphql.common.error;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {

    private static final Logger log = LoggerFactory.getLogger(GraphQlExceptionResolver.class);

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        if (ex instanceof BusinessError be) {
            BusinessErrorCode code = be.getCode();
            log.warn("Business error [{}] {}: {}", code.customCode(), code.name(), be.getMessage());
            return build(env, be.getMessage(), code, mapErrorType(code.httpStatus()));
        }
        if (ex instanceof TechnicalError te) {
            TechnicalErrorCode code = te.getCode();
            log.error("Technical error [{}] {}: {}", code.customCode(), code.name(), te.getMessage(), te);
            return build(env, te.getMessage(), code, ErrorType.INTERNAL_ERROR);
        }
        return null;
    }

    private GraphQLError build(DataFetchingEnvironment env, String message, IErrorDefinition def, ErrorType errorType) {
        return GraphqlErrorBuilder.newError(env)
                .message(message)
                .errorType(errorType)
                .extensions(Map.of(
                        "code", def.name(),
                        "customCode", def.customCode(),
                        "httpStatus", def.httpStatus()
                ))
                .build();
    }

    private ErrorType mapErrorType(int httpStatus) {
        return switch (httpStatus) {
            case 400, 409 -> ErrorType.BAD_REQUEST;
            case 401 -> ErrorType.UNAUTHORIZED;
            case 403 -> ErrorType.FORBIDDEN;
            case 404 -> ErrorType.NOT_FOUND;
            default -> ErrorType.INTERNAL_ERROR;
        };
    }
}
