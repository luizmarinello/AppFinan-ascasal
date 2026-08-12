# finance-couples

App financeiro individual + compartilhado. O conceito central é **"Meu dinheiro / Seu dinheiro / Nosso dinheiro"**: cada pessoa tem seu espaço financeiro privado e, juntas, uma vida financeira conjunta — sem que uma relação dê acesso automático aos dados pessoais da outra.

Modelado como `Relationship` (não `Couple`), para evoluir de casal para qualquer dupla/grupo.

## Stack

| Camada | Tecnologia |
|--------|-----------|
| Backend | Java 21 · Spring Boot 3.5 · Spring Data JPA |
| Banco | PostgreSQL · Flyway (migrations) |
| Docs API | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5 · Testcontainers |
| Frontend | Next.js (PWA) — *próximas fases* |
| Infra | Docker Compose |

Dinheiro é representado em **`BigDecimal(19,4)`** (`NUMERIC(19,4)` no banco) — nunca `float`/`double`.

## Estrutura

```
finance-couples/
├── api/          # Backend Spring Boot (Maven, via wrapper ./mvnw)
├── web/          # Frontend Next.js PWA (próximas fases)
├── docs/         # Arquitetura, banco, API, segurança, etc.
├── docker-compose.yml
└── .env.example
```

## Como rodar (local)

Pré-requisitos: **Docker** e **Java 21** (o Maven vem via wrapper).

```bash
cp .env.example .env        # ajuste a senha do Postgres
docker compose up -d db     # sobe só o Postgres
cd api && ./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`.

- Saúde (liveness): `GET /health`
- Saúde detalhada: `GET /actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Subir tudo em containers (API + banco):

```bash
docker compose up -d --build
```

### Testes

```bash
cd api && ./mvnw verify
```

Os testes de integração sobem um Postgres real via Testcontainers (precisa do Docker rodando).

## Documentação

Veja [`docs/`](docs/): [arquitetura](docs/architecture.md), [banco](docs/database.md), [API](docs/api.md), [segurança](docs/security.md), [notificações](docs/notifications.md), [deploy](docs/deployment.md), [decisões](docs/decisions.md), [roadmap](docs/roadmap.md).

## Status

**Fase 1 — Infra.** Esqueleto do backend, Docker Compose, Flyway e `/health` funcionando. Autenticação, domínio financeiro e frontend nas fases seguintes (ver [roadmap](docs/roadmap.md)).
