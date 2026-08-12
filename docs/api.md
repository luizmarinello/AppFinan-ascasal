# API

REST sobre HTTPS. Documentação viva em **Swagger UI** (`/swagger-ui.html`) e OpenAPI JSON (`/v3/api-docs`), gerados por springdoc. O frontend consome um cliente TypeScript gerado a partir desse OpenAPI.

## Convenções

- JSON em `camelCase`.
- Datas em ISO-8601 (UTC no transporte; exibição no timezone do usuário).
- Valores monetários trafegam como string decimal (ex.: `"2000.0000"`) para não perder precisão.
- Erros no formato Problem Details (`application/problem+json`).
- Filtro por `context` e checagem de propriedade acontecem **no servidor** — o cliente nunca escolhe dados de outro usuário via parâmetro.

## Já implementado

**Fase 1 — infra**

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/health` | Liveness (rápido, sem tocar em recursos). |
| GET | `/actuator/health` | Saúde detalhada (inclui banco). |
| GET | `/swagger-ui.html` | Documentação interativa. |

**Fase 2 — autenticação** (endpoints públicos exceto `/me`)

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/auth/register` | Cria conta e já autentica (201). |
| POST | `/auth/login` | Autentica; retorna access token + cookie de refresh. |
| POST | `/auth/refresh` | Rotaciona o refresh (cookie) e emite novo access token. |
| POST | `/auth/logout` | Encerra a sessão e limpa o cookie. |
| POST | `/auth/forgot-password` | Solicita recuperação (sempre 200; sem enumeração). |
| POST | `/auth/reset-password` | Redefine a senha via token. |
| GET | `/me` | Perfil do usuário autenticado. |
| PATCH | `/me` | Atualiza perfil. |
| DELETE | `/me` | Exclui a conta (soft delete). |

- **Access token**: JWT (Bearer), validade curta (15 min). Enviado em `Authorization: Bearer <token>`.
- **Refresh token**: opaco, em cookie `httpOnly`/`SameSite=Strict`/path `/auth`; rotacionado a cada uso, com detecção de reuso (derruba a família).
- Senhas com **Argon2id**. Rate limiting nos endpoints sensíveis.

## Planejado (próximas fases)

```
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
