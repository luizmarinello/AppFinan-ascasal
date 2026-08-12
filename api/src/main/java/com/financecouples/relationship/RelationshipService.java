package com.financecouples.relationship;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financecouples.auth.Tokens;
import com.financecouples.common.error.ApiException;
import com.financecouples.relationship.dto.InvitationResponse;
import com.financecouples.relationship.dto.MemberView;
import com.financecouples.relationship.dto.RelationshipResponse;
import com.financecouples.user.User;
import com.financecouples.user.UserRepository;

@Service
public class RelationshipService {

    /** Validade do convite. */
    private static final Duration INVITATION_TTL = Duration.ofDays(7);

    private final RelationshipRepository relationships;
    private final RelationshipMemberRepository members;
    private final InvitationRepository invitations;
    private final UserRepository users;

    public RelationshipService(RelationshipRepository relationships, RelationshipMemberRepository members,
            InvitationRepository invitations, UserRepository users) {
        this.relationships = relationships;
        this.members = members;
        this.invitations = invitations;
        this.users = users;
    }

    private static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    // ===== Autorização por contexto (reutilizado nas próximas fases) =====

    public boolean isActiveMember(UUID userId, UUID relationshipId) {
        return members.findByRelationshipIdAndUserId(relationshipId, userId)
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .isPresent();
    }

    public Optional<UUID> activeRelationshipId(UUID userId) {
        return members.findByUserIdAndStatus(userId, MemberStatus.ACTIVE)
                .map(RelationshipMember::getRelationshipId);
    }

    // ===== Convites =====

    @Transactional
    public InvitationResponse createInvitation(UUID inviterId, String inviterEmail, String rawInviteeEmail) {
        String inviteeEmail = normalize(rawInviteeEmail);
        if (inviteeEmail.equals(normalize(inviterEmail))) {
            throw ApiException.badRequest("Você não pode convidar a si mesmo.");
        }
        if (members.findByUserIdAndStatus(inviterId, MemberStatus.ACTIVE).isPresent()) {
            throw ApiException.conflict("Você já está em uma relação ativa.");
        }
        if (invitations.existsByInviterIdAndStatus(inviterId, InvitationStatus.PENDING)) {
            throw ApiException.conflict("Você já tem um convite pendente.");
        }
        Invitation inv = new Invitation(
                inviterId, inviteeEmail, Tokens.randomToken(), Instant.now().plus(INVITATION_TTL));
        invitations.save(inv);
        return InvitationResponse.from(inv, inviterEmail);
    }

    @Transactional(readOnly = true)
    public List<InvitationResponse> listReceived(String inviteeEmail) {
        Instant now = Instant.now();
        return invitations.findByInviteeEmailAndStatus(normalize(inviteeEmail), InvitationStatus.PENDING).stream()
                .filter(inv -> inv.isPending(now))
                .map(inv -> InvitationResponse.from(inv, emailOf(inv.getInviterId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InvitationResponse> listSent(UUID inviterId, String inviterEmail) {
        Instant now = Instant.now();
        return invitations.findByInviterIdAndStatus(inviterId, InvitationStatus.PENDING).stream()
                .filter(inv -> inv.isPending(now))
                .map(inv -> InvitationResponse.from(inv, inviterEmail))
                .toList();
    }

    @Transactional
    public RelationshipResponse accept(UUID inviteeUserId, String inviteeEmail, UUID invitationId) {
        Invitation inv = invitations.findById(invitationId)
                .orElseThrow(() -> ApiException.notFound("Convite não encontrado."));
        if (!normalize(inviteeEmail).equals(inv.getInviteeEmail())) {
            throw ApiException.forbidden("Este convite não é para você.");
        }
        if (!inv.isPending(Instant.now())) {
            throw ApiException.badRequest("Convite inválido ou expirado.");
        }
        if (inv.getInviterId().equals(inviteeUserId)) {
            throw ApiException.badRequest("Você não pode aceitar seu próprio convite.");
        }
        if (members.findByUserIdAndStatus(inviteeUserId, MemberStatus.ACTIVE).isPresent()) {
            throw ApiException.conflict("Você já está em uma relação ativa.");
        }
        if (members.findByUserIdAndStatus(inv.getInviterId(), MemberStatus.ACTIVE).isPresent()) {
            throw ApiException.conflict("Quem convidou já está em outra relação ativa.");
        }

        Relationship rel = relationships.save(new Relationship(RelationshipType.COUPLE));
        members.save(new RelationshipMember(rel.getId(), inv.getInviterId(), MemberRole.OWNER));
        members.save(new RelationshipMember(rel.getId(), inviteeUserId, MemberRole.MEMBER));
        inv.setRelationshipId(rel.getId());
        inv.setStatus(InvitationStatus.ACCEPTED);
        invitations.save(inv);
        return toResponse(rel);
    }

    @Transactional
    public void decline(String inviteeEmail, UUID invitationId) {
        Invitation inv = invitations.findById(invitationId)
                .orElseThrow(() -> ApiException.notFound("Convite não encontrado."));
        if (!normalize(inviteeEmail).equals(inv.getInviteeEmail())) {
            throw ApiException.forbidden("Este convite não é para você.");
        }
        if (inv.getStatus() != InvitationStatus.PENDING) {
            throw ApiException.badRequest("Convite não está pendente.");
        }
        inv.setStatus(InvitationStatus.DECLINED);
        invitations.save(inv);
    }

    @Transactional
    public void cancel(UUID inviterId, UUID invitationId) {
        Invitation inv = invitations.findById(invitationId)
                .orElseThrow(() -> ApiException.notFound("Convite não encontrado."));
        if (!inv.getInviterId().equals(inviterId)) {
            throw ApiException.forbidden("Você não enviou este convite.");
        }
        if (inv.getStatus() != InvitationStatus.PENDING) {
            throw ApiException.badRequest("Convite não está pendente.");
        }
        inv.setStatus(InvitationStatus.CANCELLED);
        invitations.save(inv);
    }

    // ===== Relação =====

    @Transactional(readOnly = true)
    public RelationshipResponse current(UUID userId) {
        RelationshipMember m = members.findByUserIdAndStatus(userId, MemberStatus.ACTIVE)
                .orElseThrow(() -> ApiException.notFound("Você não está em uma relação ativa."));
        Relationship rel = relationships.findById(m.getRelationshipId())
                .orElseThrow(() -> ApiException.notFound("Relação não encontrada."));
        return toResponse(rel);
    }

    /** Encerrar = freeze: preserva histórico, marca relação ENDED e membros LEFT. */
    @Transactional
    public void end(UUID userId, UUID relationshipId) {
        Relationship rel = relationships.findById(relationshipId)
                .orElseThrow(() -> ApiException.notFound("Relação não encontrada."));
        RelationshipMember me = members.findByRelationshipIdAndUserId(relationshipId, userId)
                .orElseThrow(() -> ApiException.forbidden("Você não é membro desta relação."));
        if (rel.getStatus() != RelationshipStatus.ACTIVE || me.getStatus() != MemberStatus.ACTIVE) {
            throw ApiException.badRequest("Relação já encerrada.");
        }
        Instant now = Instant.now();
        rel.end(now);
        relationships.save(rel);
        for (RelationshipMember m : members.findByRelationshipId(relationshipId)) {
            if (m.getStatus() == MemberStatus.ACTIVE) {
                m.leave(now);
                members.save(m);
            }
        }
    }

    // ===== helpers =====

    private String emailOf(UUID userId) {
        return users.findById(userId).map(User::getEmail).orElse(null);
    }

    private RelationshipResponse toResponse(Relationship rel) {
        List<MemberView> views = members.findByRelationshipId(rel.getId()).stream()
                .map(m -> {
                    User u = users.findById(m.getUserId()).orElse(null);
                    return new MemberView(
                            m.getUserId(),
                            u != null ? u.getName() : null,
                            u != null ? u.getEmail() : null,
                            m.getRole().name(),
                            m.getStatus().name());
                })
                .toList();
        return new RelationshipResponse(
                rel.getId(), rel.getType().name(), rel.getStatus().name(),
                rel.getCreatedAt(), rel.getEndedAt(), views);
    }
}
