package com.huy.graphql.id.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Size(max = 255) String password
) {
}
