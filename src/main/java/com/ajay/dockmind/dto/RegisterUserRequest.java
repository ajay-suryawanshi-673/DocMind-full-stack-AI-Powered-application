package com.ajay.dockmind.dto;



import com.ajay.dockmind.entity.Role;

public record RegisterUserRequest(
        String username,
        String email,
        String password
) {
}
