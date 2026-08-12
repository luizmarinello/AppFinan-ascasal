# API

REST sobre HTTPS. Documentação viva em **Swagger UI** (`/swagger-ui.html`) e OpenAPI JSON (`/v3/api-docs`), gerados por springdoc. O frontend consome um cliente TypeScript gerado a partir desse OpenAPI.

## Convenções

- JSON em `camelCase`.
- Datas em ISO-8601 (UTC no transporte; exibição no timezone do usuário).
- Valores monetários trafegam como string decimal (ex.: `"2000.0000"`) para não perder precisão.
- Erros no formato Problem Details (`application/problem+json`).
- Filtro por `context` e checagem de propriedade acontecem **no servidor** — o cliente nunca escolhe dados de outro usuário via parâmetro.

## Já implementado (Fase 1)

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/health` | Liveness (rápido, sem tocar em recursos). |
| GET | `/actuator/health` | Saúde detalhada (inclui banco). |
| GET | `/swagger-ui.html` | Documentação interativa. |

## Planejado (próximas fases)

```
POST   /auth/register        POST /auth/login       POST /auth/refresh
POST   /auth/logout          POST /auth/forgot      POST /auth/reset
GET    /me                   PATCH /me              DELETE /me

POST   /relationships/invitations
POST   /relationships/invitations/{id}/accept | /decline | /cancel
POST   /relationships/{id}/end

GET/POST/PATCH/DELETE  /accounts
GET/POST/PATCH/DELETE  /transactions?context=&period=&category=&type=
POST   /transactions/transfer
GET/POST  /categories
GET/POST/PATCH  /goals
GET/POST/PATCH  /budgets
GET    /dashboard/personal      GET /dashboard/shared
GET    /notifications           PATCH /notifications/{id}/read
GET/PATCH  /notification-preferences
POST   /devices
GET    /events                  (SSE — atividade conjunta)
```

Todos os endpoints de domínio exigem autenticação e passam pela autorização de propriedade + contexto ([security.md](security.md)).
