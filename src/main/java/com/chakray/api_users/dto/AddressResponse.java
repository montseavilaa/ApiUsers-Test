package com.chakray.api_users.dto;

public record AddressResponse(
        int id,
        String name,
        String street,
        String country_code
) {}