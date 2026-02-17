package com.chakray.api_users.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddressCreateRequest(
        @NotNull Integer id,
        @NotBlank String name,
        @NotBlank String street,

        @JsonProperty("country_code")
        @NotBlank String countryCode
) {}