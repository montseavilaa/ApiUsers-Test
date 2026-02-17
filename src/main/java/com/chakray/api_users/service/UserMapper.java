package com.chakray.api_users.service;

import com.chakray.api_users.dto.AddressResponse;
import com.chakray.api_users.dto.UserResponse;
import com.chakray.api_users.model.Address;
import com.chakray.api_users.model.User;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class UserMapper {

    private final DateTimeFormatter mgFmt;

    public UserMapper(DateTimeFormatter mgFmt) {
        this.mgFmt = mgFmt;
    }

    public UserResponse toResponse(User u) {
        String createdAt = (u.getCreatedAt() == null)
                ? null
                : u.getCreatedAt().format(mgFmt);

        List<AddressResponse> addressResponses = (u.getAddresses() == null)
                ? List.of()
                : u.getAddresses().stream()
                .map(this::toResponse)
                .toList();

        return new UserResponse(
                u.getId(),
                u.getEmail(),
                u.getName(),
                u.getPhone(),
                u.getTaxId(),
                createdAt,
                addressResponses
        );
    }

    public AddressResponse toResponse(Address a) {
        return new AddressResponse(
                a.getId(),
                a.getName(),
                a.getStreet(),
                a.getCountryCode()
        );
    }
}
