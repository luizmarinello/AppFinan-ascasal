# Arquitetura

## Visão do produto

Plataforma de gestão financeira **individual + compartilhada**. Três espaços:

- **Pessoal de A** — privado, só A vê.
- **Pessoal de B** — privado, só B vê.
- **Conjunto (Relação)** — ambos veem.

O que define visibilidade é o **contexto** de cada dado (`PERSONAL` / `SHARED`), **não** o vínculo entre as pessoas. Uma relação não concede acesso automático aos dados pessoais do parceiro. O sistema é usável por uma pessoa sozinha.

## Componentes

```
┌──────────────────────────────────────────────┐
│  PWA (Next.js)  — mobile-first, instalável    │
│  Service Worker: cache de leitura + push       │
└───────────────┬──────────────────────────────┘
                │ HTTPS (REST + SSE)
                │ Access token curto + refresh (cookie httpOnly)
┌───────────────▼──────────────────────────────┐
│  API (Spring Boot 3.5, Java 21)               │
│  Módulos por feature:                          │
│   auth · users · relationships · accounts      │
│   transactions · categories · goals · budgets  │
│   notifications                                │
│  AuthorizationService (propriedade + contexto) │
│  Scheduler idempotente (recorrências/resumos)  │
└───────────────┬──────────────────────────────┘
                │ JPA
        ┌───────▼────────┐
        │  PostgreSQL     │  (soft delete, audit_log, Flyway)
        └─────────────────┘
```

**Monólito modular:** um único deploy da API, organizado internamente por feature (pacote por módulo, cada um com controller/service/repository/domain). Simples de operar, fácil de fatiar depois se necessário.

## Regra central de autorização

Toda leitura/escrita de recurso financeiro passa por:

```
recurso.context == PERSONAL  →  autorizado ⇔ recurso.ownerUserId == usuárioAutenticado
recurso.context == SHARED    →  autorizado ⇔ usuárioAutenticado é membro ATIVO
                                  da relação dona do recurso
```

Enforçado no backend (nunca só no frontend), com suíte de testes de autorização dedicada. Detalhes em [security.md](security.md).

## Decisões transversais

- **Dinheiro:** `BigDecimal(19,4)` / `NUMERIC(19,4)`. Nunca float. Ver [decisions.md](decisions.md).
- **Transferência ≠ receita/despesa:** duas pernas ligadas por `transfer_group_id`, excluídas dos somatórios de receita/despesa.
- **Recorrências idempotentes:** `last_generated_period` impede duplicação.
- **Timezone do usuário** para tudo dependente de hora.
- **Soft delete** para dados financeiros.
- **Encerrar relação = freeze:** não apaga histórico, bloqueia novos lançamentos conjuntos.

## Sincronização e offline

- **Sync do casal:** SSE (Server-Sent Events) para refletir atividade conjunta rapidamente. Polling curto como fallback.
- **Offline (MVP):** apenas leitura (cache do Service Worker). Escrita offline com resolução de conflito fica para a Fase 10.

## Frontend

PWA com Next.js, mobile-first. Consome a API via cliente TypeScript **gerado a partir do OpenAPI** (springdoc), recuperando tipagem através da fronteira mesmo com backend em Java. Rota de escape: empacotar em Capacitor para push nativo/lojas, sem reescrever.
