package com.chakray.api_users.controller;

import com.chakray.api_users.dto.UserCreateRequest;
import com.chakray.api_users.dto.UserPatchRequest;
import com.chakray.api_users.dto.UserResponse;
import com.chakray.api_users.service.UserMapper;
import com.chakray.api_users.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Users", description = "Operations related to users management")
@RestController
@RequestMapping("/users")
public class UsersController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UsersController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @Operation(summary = "Get users")
    @GetMapping
    public List<UserResponse> getUsers(
            @RequestParam(required = false) String sortedBy,
            @RequestParam(required = false) String filter
    ) {
        return userService.getUsers(sortedBy, filter)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Operation(summary = "Create a new user")
    @PostMapping
    public UserResponse create(@Valid @RequestBody UserCreateRequest req) {
        var u = userService.createUser(req);
        return userMapper.toResponse(u);
    }

    @Operation(summary = "Update information for any user")
    @PatchMapping("/{id}")
    public UserResponse patch(@PathVariable UUID id, @Valid @RequestBody UserPatchRequest req) {
        var u = userService.patchUser(id, req);
        return userMapper.toResponse(u);
    }

    @Operation(summary = "Delete users")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
