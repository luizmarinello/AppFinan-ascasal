package com.financecouples.relationship;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

    List<Invitation> findByInviteeEmailAndStatus(String inviteeEmail, InvitationStatus status);

    List<Invitation> findByInviterIdAndStatus(UUID inviterId, InvitationStatus status);

    boolean existsByInviterIdAndStatus(UUID inviterId, InvitationStatus status);
}
