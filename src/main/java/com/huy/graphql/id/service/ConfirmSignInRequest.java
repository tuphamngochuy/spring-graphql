package com.huy.graphql.id.service;

import com.huy.graphql.common.validation.OtpCode;
import jakarta.validation.constraints.NotBlank;

public record ConfirmSignInRequest(
        @NotBlank @OtpCode String code
) {
}
