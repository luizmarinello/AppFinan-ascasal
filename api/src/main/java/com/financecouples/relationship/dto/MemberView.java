package com.financecouples.relationship.dto;

import java.util.UUID;

public record MemberView(
        UUID userId,
        String name,
        String email,
        String role,
        String status) {
}
