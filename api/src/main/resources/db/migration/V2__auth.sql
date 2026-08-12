-- =====================================================================
-- V2 — Autenticação: usuários, refresh tokens e recuperação de senha
-- =====================================================================

CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(120)  NOT NULL,
    -- e-mail normalizado para minúsculas na aplicação (case-insensitive sem citext)
    email         VARCHAR(254)  NOT NULL UNIQUE,
    password_hash VARCHAR(255)  NOT NULL,
    photo_url     VARCHAR(500),
    currency      VARCHAR(3)    NOT NULL DEFAULT 'BRL',
    locale        VARCHAR(10)   NOT NULL DEFAULT 'pt-BR',
    timezone      VARCHAR(64)   NOT NULL DEFAULT 'America/Sao_Paulo',
    status        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now()
);

-- Refresh tokens (rotativos). Guardamos apenas o HASH (sha-256 hex) do token
-- opaco; o valor em claro só existe no cookie do cliente.
CREATE TABLE refresh_token (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    family_id   UUID        NOT NULL,
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN     NOT NULL DEFAULT FALSE,
    replaced_by UUID        REFERENCES refresh_token(id),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_token_user   ON refresh_token(user_id);
CREATE INDEX idx_refresh_token_family ON refresh_token(family_id);

-- Tokens de recuperação de senha (uso único, com expiração).
CREATE TABLE password_reset_token (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at    TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_password_reset_user ON password_reset_token(user_id);
