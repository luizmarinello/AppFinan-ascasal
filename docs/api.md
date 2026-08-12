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

**Fase 3 — relações** (autenticado)

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/relationships/invitations` | Envia convite (`inviteeEmail`). |
| GET | `/relationships/invitations?box=received\|sent` | Lista convites pendentes. |
| POST | `/relationships/invitations/{id}/accept` | Aceita (cria a relação com 2 membros). |
| POST | `/relationships/invitations/{id}/decline` | Recusa (destinatário). |
| POST | `/relationships/invitations/{id}/cancel` | Cancela (quem convidou). |
| GET | `/relationships/me` | Relação ativa do usuário. |
| POST | `/relationships/{id}/end` | Encerra (freeze; preserva histórico). |

Regras: um usuário só pode estar em **uma relação ativa** (garantido por índice único parcial no banco); aceitar/recusar é só do destinatário (403 caso contrário); cancelar é só de quem convidou.

**Fase 4a — contas** (autenticado; autorização por contexto)

| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/accounts` | Cria conta `PERSONAL` (dono) ou `SHARED` (relação ativa). |
| GET | `/accounts` | Lista contas visíveis (pessoais + conjuntas da relação). |
| GET | `/accounts/{id}` | Detalha (403 se sem acesso ao contexto). |
| PATCH | `/accounts/{id}` | Atualiza (nome/tipo/status). |
| DELETE | `/accounts/{id}` | Arquiva (soft delete). |

Autorização central em `ContextAuthorization`: `PERSONAL ⇒ dono`; `SHARED ⇒ membro ativo`. Saldos em `NUMERIC(19,4)` / `BigDecimal`.

## Planejado (próximas fases)

```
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
