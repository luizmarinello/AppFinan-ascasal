# Banco de dados

**PostgreSQL** + **Flyway** (migrations versionadas em `api/src/main/resources/db/migration`). O Hibernate roda com `ddl-auto=validate` — **o Flyway é o único dono do schema**.

## Migrations

| Versão | O que faz |
|--------|-----------|
| `V1__baseline.sql` | Habilita extensão `citext` (acabou não usada — ver ADR-012). |
| `V2__auth.sql` | `users`, `refresh_token`, `password_reset_token`. E-mail em `VARCHAR(254)` normalizado na app. |

Convenção: `V{n}__descricao_em_snake_case.sql`. Migrations são **imutáveis** depois de aplicadas — nunca editar uma já executada; criar a próxima.

## Dinheiro

Colunas monetárias: `NUMERIC(19,4)` ↔ `BigDecimal` no Java. Sempre `setScale(4, RoundingMode.HALF_EVEN)` nas operações. Justificativa em [decisions.md](decisions.md).

## Modelo planejado (fases 3–9)

> Ainda **não** criado. Serve de mapa para as próximas migrations.

```
User(id, name, email[citext, unique], password_hash, photo_url,
     currency, locale, timezone, status, created_at, updated_at)

Relationship(id, type[COUPLE|DUO|FAMILY], status[ACTIVE|ENDED],
             created_at, ended_at)

RelationshipMember(id, relationship_id, user_id, role,
                   status[ACTIVE|LEFT], joined_at, left_at)   -- UNIQUE(relationship_id, user_id)

Invitation(id, relationship_id, inviter_id, invitee_email,
           status[PENDING|ACCEPTED|DECLINED|CANCELLED|EXPIRED],
           token, expires_at, created_at)

Account(id, owner_user_id?, relationship_id?, context[PERSONAL|SHARED],
        name, type[CASH|CHECKING|SAVINGS|WALLET|CREDIT_CARD|INVESTMENT],
        initial_balance NUMERIC(19,4), currency, status, created_at, updated_at)
   -- CHECK: PERSONAL ⇒ owner_user_id NOT NULL, relationship_id NULL
   --        SHARED   ⇒ relationship_id NOT NULL, owner_user_id NULL

Category(id, owner_user_id?, relationship_id?, context, name, icon, parent_id?, is_system)

Transaction(id, account_id, created_by_user_id, relationship_id?,
            context[PERSONAL|SHARED], type[INCOME|EXPENSE|TRANSFER],
            amount NUMERIC(19,4), currency, description, category_id?,
            occurred_at, payment_method, note,
            transfer_group_id?, recurring_transaction_id?,
            status[CONFIRMED|PENDING], deleted_at, created_at, updated_at)

TransactionParticipant(id, transaction_id, user_id, paid NUMERIC(19,4), owed NUMERIC(19,4))
TransactionSplit(id, transaction_id, user_id, kind[PERCENT|FIXED], value NUMERIC(19,4))

RecurringTransaction(id, <template>, frequency, interval, next_run_at,
                     timezone, last_generated_period, status)

Goal(id, owner_user_id?, relationship_id?, context, name, description,
     target NUMERIC(19,4), current NUMERIC(19,4), deadline, category_id?, priority, status)

Budget(id, owner_user_id?, relationship_id?, context, period[YYYY-MM], expected_income NUMERIC(19,4))
BudgetItem(id, budget_id, category_id, planned NUMERIC(19,4), alert_thresholds int[])

Notification(id, user_id, type, title, body, data_json, read_at, created_at)
NotificationPreference(id, user_id, key, enabled)
Device(id, user_id, push_subscription_json, platform, created_at)

AuditLog(id, actor_user_id, entity_type, entity_id, action, diff_json, created_at)
```

### Invariantes do modelo

- `context` explícito em toda entidade financeira — eixo da privacidade.
- `transfer_group_id` liga as duas pernas de uma transferência (não conta como receita/despesa).
- `last_generated_period` garante idempotência das recorrências.
- Cartão de crédito é só um `Account.type`; parcelas serão N `Transaction` com `status=PENDING` (fase futura, modelo já comporta).
- IDs: UUID (`gen_random_uuid()`, nativo do Postgres 13+).
