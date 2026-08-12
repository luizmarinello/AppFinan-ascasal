package com.financecouples.user.dto;

import java.time.Instant;
import java.util.UUID;

import com.financecouples.user.User;

public record UserResponse(
        UUID id,
        String name,
        String email,
        String photoUrl,
        String currency,
        String locale,
        String timezone,
        String status,
        Instant createdAt) {

    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(), u.getName(), u.getEmail(), u.getPhotoUrl(),
                u.getCurrency(), u.getLocale(), u.getTimezone(),
                u.getStatus().name(), u.getCreatedAt());
    }
}
