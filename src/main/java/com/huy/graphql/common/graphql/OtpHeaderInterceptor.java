package com.huy.graphql.common.graphql;

import com.huy.graphql.common.constant.HttpHeaders;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class OtpHeaderInterceptor implements WebGraphQlInterceptor {

    public static final String ACCESS_TOKEN_CONTEXT_KEY = "accessToken";

    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
        String token = extractToken(request.getHeaders().getFirst(HttpHeaders.X_AUTHORIZATION));
        if (token != null) {
            request.configureExecutionInput((executionInput, builder) ->
                    builder.graphQLContext(context -> context.put(ACCESS_TOKEN_CONTEXT_KEY, token))
                            .build()
            );
        }
        return chain.next(request);
    }

    private String extractToken(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) {
            return null;
        }
        String trimmed = headerValue.trim();
        if (trimmed.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            String token = trimmed.substring(BEARER_PREFIX.length()).trim();
            return token.isEmpty() ? null : token;
        }
        return trimmed;
    }
}
