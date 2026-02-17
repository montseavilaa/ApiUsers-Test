package com.chakray.api_users.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String name,
        String phone,

        @JsonProperty("tax_id")
        String taxId,

        @JsonProperty("created_at")
        String createdAt,

        List<AddressResponse> addresses
) {}