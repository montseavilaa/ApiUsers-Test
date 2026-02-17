package com.chakray.api_users.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UserCreateRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String phone,

        @NotBlank
        @JsonProperty("tax_id") String taxId,

        @NotBlank String password,

        @Valid
        @Size(min = 1, message = "addresses must contain at least 1 address")
        List<AddressCreateRequest> addresses

) {}