package com.chakray.api_users.dto;

import jakarta.validation.constraints.NotBlank;

public record UserPatchRequest(
        @NotBlank String field,
        @NotBlank String value
) {}