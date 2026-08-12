-- =====================================================================
-- V1 — Baseline
-- Habilita extensões que o schema usará nas próximas fases.
-- Não cria tabelas ainda: User/Relationship/Account/... entram nas
-- fases 3 e 4. Esta migration existe para validar o pipeline Flyway
-- e preparar o terreno.
-- =====================================================================

-- citext: comparação de e-mail sem diferenciar maiúsculas/minúsculas
-- (usaremos em User.email na Fase 3). Incluído no contrib do Postgres.
CREATE EXTENSION IF NOT EXISTS citext;
