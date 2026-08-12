package com.financecouples.relationship.dto;

import java.time.Instant;
import java.util.UUID;

import com.financecouples.relationship.Invitation;

public record InvitationResponse(
        UUID id,
        String inviterEmail,
        String inviteeEmail,
        String status,
        Instant expiresAt,
        Instant createdAt) {

    public static InvitationResponse from(Invitation inv, String inviterEmail) {
        return new InvitationResponse(
                inv.getId(), inviterEmail, inv.getInviteeEmail(),
                inv.getStatus().name(), inv.getExpiresAt(), inv.getCreatedAt());
    }
}
