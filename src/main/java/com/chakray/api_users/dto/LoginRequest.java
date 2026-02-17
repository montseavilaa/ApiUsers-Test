package com.chakray.api_users.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank
        @JsonProperty("tax_id") String taxId,

        @NotBlank String password
) {}