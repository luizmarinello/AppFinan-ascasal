package com.financecouples.relationship.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RelationshipResponse(
        UUID id,
        String type,
        String status,
        Instant createdAt,
        Instant endedAt,
        List<MemberView> members) {
}
