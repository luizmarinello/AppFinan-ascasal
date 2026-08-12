package com.financecouples.common;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.financecouples.common.error.ApiException;
import com.financecouples.relationship.RelationshipService;

/**
 * Autorização por contexto — o guardião central da privacidade.
 *
 * <pre>
 * PERSONAL → autorizado ⇔ ownerUserId == usuárioAutenticado
 * SHARED   → autorizado ⇔ usuário é membro ATIVO da relação dona
 * </pre>
 *
 * Usado por contas, transações, metas e orçamentos. Nunca confiar no frontend.
 */
@Service
public class ContextAuthorization {

    private final RelationshipService relationships;

    public ContextAuthorization(RelationshipService relationships) {
        this.relationships = relationships;
    }

    /** Relação ativa do usuário, se houver (para listagens que não devem falhar). */
    public Optional<UUID> activeRelationshipId(UUID userId) {
        return relationships.activeRelationshipId(userId);
    }

    /** Relação ativa exigida para criar/gerir recursos SHARED. */
    public UUID requireActiveRelationship(UUID userId) {
        return relationships.activeRelationshipId(userId)
                .orElseThrow(() -> ApiException.conflict(
                        "Você precisa de uma relação ativa para dados conjuntos."));
    }

    /** Garante acesso ao recurso; lança 403 caso contrário. */
    public void requireAccess(UUID userId, Context context, UUID ownerUserId, UUID relationshipId) {
        boolean ok = switch (context) {
            case PERSONAL -> userId.equals(ownerUserId);
            case SHARED -> relationshipId != null && relationships.isActiveMember(userId, relationshipId);
        };
        if (!ok) {
            throw ApiException.forbidden("Acesso negado.");
        }
    }
}
