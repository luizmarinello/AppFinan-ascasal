-- =====================================================================
-- V3 — Relações entre usuários (convite/aceite/encerramento)
-- Modelado como Relationship genérica (não "Couple"): no MVP, 2 membros.
-- =====================================================================

CREATE TABLE relationship (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type       VARCHAR(20)  NOT NULL DEFAULT 'COUPLE',   -- COUPLE|DUO|FAMILY
    status     VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',   -- ACTIVE|ENDED
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    ended_at   TIMESTAMPTZ
);

CREATE TABLE relationship_member (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    relationship_id UUID        NOT NULL REFERENCES relationship(id) ON DELETE CASCADE,
    user_id         UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role            VARCHAR(20) NOT NULL,                 -- OWNER|MEMBER
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',-- ACTIVE|LEFT
    joined_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    left_at         TIMESTAMPTZ,
    UNIQUE (relationship_id, user_id)
);
CREATE INDEX idx_member_user ON relationship_member(user_id);

-- Invariante forte: um usuário só pode estar em UMA relação ativa por vez.
CREATE UNIQUE INDEX ux_member_active_user
    ON relationship_member(user_id) WHERE status = 'ACTIVE';

CREATE TABLE invitation (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    inviter_id      UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    invitee_email   VARCHAR(254) NOT NULL,
    relationship_id UUID         REFERENCES relationship(id),  -- definido no aceite
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING',   -- PENDING|ACCEPTED|DECLINED|CANCELLED|EXPIRED
    token           VARCHAR(64)  NOT NULL UNIQUE,
    expires_at      TIMESTAMPTZ  NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_invitation_invitee ON invitation(invitee_email);
CREATE INDEX idx_invitation_inviter ON invitation(inviter_id);
