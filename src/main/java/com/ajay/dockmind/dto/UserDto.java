package com.ajay.dockmind.dto;

import com.ajay.dockmind.entity.Role;

import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        String email,
        Role role
) {
}
