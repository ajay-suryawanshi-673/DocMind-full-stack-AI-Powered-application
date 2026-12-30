package com.ajay.dockmind.dto;

public record LoginResponse(
        String accessToken,
        UserDto user
) {
}
