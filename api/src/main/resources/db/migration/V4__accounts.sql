-- =====================================================================
-- V4 — Contas financeiras (abstração de "onde está o dinheiro")
-- =====================================================================

CREATE TABLE account (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    context         VARCHAR(20)   NOT NULL,           -- PERSONAL|SHARED
    owner_user_id   UUID          REFERENCES users(id) ON DELETE CASCADE,
    relationship_id UUID          REFERENCES relationship(id),
    name            VARCHAR(120)  NOT NULL,
    type            VARCHAR(20)   NOT NULL,           -- CASH|CHECKING|SAVINGS|WALLET|CREDIT_CARD|INVESTMENT
    initial_balance NUMERIC(19,4) NOT NULL DEFAULT 0,
    currency        VARCHAR(3)    NOT NULL DEFAULT 'BRL',
    status          VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE|ARCHIVED
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),

    -- Coerência do contexto (a privacidade começa no schema):
    CONSTRAINT chk_account_context CHECK (
        (context = 'PERSONAL' AND owner_user_id IS NOT NULL AND relationship_id IS NULL) OR
        (context = 'SHARED'   AND relationship_id IS NOT NULL AND owner_user_id IS NULL)
    )
);
CREATE INDEX idx_account_owner        ON account(owner_user_id);
CREATE INDEX idx_account_relationship ON account(relationship_id);
