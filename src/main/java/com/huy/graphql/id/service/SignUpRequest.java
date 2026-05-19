package com.huy.graphql.id.service;

import com.huy.graphql.common.validation.EmailOrPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @NotBlank @Size(max = 100) @EmailOrPhone String username,
        @NotBlank @Size(max = 255) String password,
        @NotBlank @Size(max = 255) String displayName
) {
}
