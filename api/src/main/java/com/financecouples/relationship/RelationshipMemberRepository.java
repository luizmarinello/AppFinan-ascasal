package com.financecouples.relationship;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RelationshipMemberRepository extends JpaRepository<RelationshipMember, UUID> {

    /** Membership ativa do usuário (no máximo uma, garantida por índice único parcial). */
    Optional<RelationshipMember> findByUserIdAndStatus(UUID userId, MemberStatus status);

    Optional<RelationshipMember> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId);

    List<RelationshipMember> findByRelationshipId(UUID relationshipId);
}
