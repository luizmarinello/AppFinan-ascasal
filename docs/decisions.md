# Decisões de arquitetura (ADRs)

Registro curto das decisões e do porquê. Data: 2026-08-12.

## ADR-001 — Plataforma: PWA-first (Next.js)
**Decisão:** PWA com Next.js, com rota de escape para Capacitor.
**Por quê:** menor custo, um só código para Android/iOS/web, sem fricção de loja no MVP. iOS suporta Web Push desde 16.4 (com "adicionar à tela de início"). Capacitor permite push nativo/lojas depois sem reescrever.
**Trade-off:** push no iOS exige app instalado — aceitável para o público (dupla engajada).

## ADR-002 — Backend: Java / Spring Boot
**Decisão:** Spring Boot 3.5 (Java 21, Maven).
**Por quê:** escolha do usuário, alinhada à sua experiência (outros projetos em Spring/Flyway). Perde-se o monorepo de tipos compartilhados; recupera-se parte via cliente TS gerado do OpenAPI.

## ADR-003 — Dinheiro: BigDecimal(19,4)
**Decisão:** `BigDecimal` escala 4 no Java, `NUMERIC(19,4)` no Postgres. Nunca `float`/`double`.
**Por quê:** evita erros de arredondamento; escala 4 acomoda divisões e percentuais (splits) sem perda. Sempre `setScale(4, RoundingMode.HALF_EVEN)`.
**Alternativa considerada:** inteiros em centavos (`long`) — descartada a pedido do usuário.

## ADR-004 — Relação genérica (`Relationship`, não `Couple`)
**Decisão:** entidade `Relationship` + `RelationshipMember`.
**Por quê:** permite evoluir de casal para dupla/família/sócios sem remodelar. No MVP, 2 membros.

## ADR-005 — Privacidade por contexto
**Decisão:** `context` (`PERSONAL`/`SHARED`) em toda entidade financeira; autorização por propriedade + contexto no backend.
**Por quê:** requisito central — relação não dá acesso automático a dado pessoal. Nunca confiar no frontend.

## ADR-006 — Transferência não é receita/despesa
**Decisão:** duas pernas ligadas por `transfer_group_id`, excluídas dos somatórios.
**Por quê:** mover dinheiro entre contas próprias não altera patrimônio; contar como despesa/receita distorce relatórios.

## ADR-007 — Recorrências idempotentes
**Decisão:** marcador `last_generated_period` no template recorrente.
**Por quê:** garantir que reexecução do scheduler nunca duplique lançamento.

## ADR-008 — Encerrar relação = freeze
**Decisão:** ao encerrar, marcar `Relationship=ENDED` e membros `LEFT`; preservar histórico; bloquear novos lançamentos `SHARED`.
**Por quê:** dados financeiros históricos não podem sumir; só se impede a continuidade.

## ADR-009 — Offline só-leitura no MVP
**Decisão:** cache de leitura via Service Worker; escrita offline (com resolução de conflito) só na Fase 10.
**Por quê:** escrita offline agrega complexidade de sincronização desproporcional ao MVP.

## ADR-010 — Sync do casal via SSE
**Decisão:** Server-Sent Events para refletir atividade conjunta; polling como fallback.
**Por quê:** o casal só precisa "perceber" mudanças; WebSocket bidirecional seria excesso.

## ADR-012 — E-mail: VARCHAR normalizado, não citext (2026-08-12)
**Decisão:** coluna `email VARCHAR(254)`; case-insensitivity garantida normalizando para minúsculas na aplicação (trim + lowercase no `AuthService`).
**Por quê:** o Hibernate `ddl-auto=validate` rejeita o tipo `citext` (reportado como `Types#OTHER`). Normalizar no app é portável, simples e evita atrito de validação. A extensão `citext` criada na V1 permanece (migration já publicada é imutável), porém sem uso.

## ADR-013 — Sessões: JWT access curto + refresh rotativo opaco (2026-08-12)
**Decisão:** access token JWT (HS256, 15 min); refresh token opaco em cookie httpOnly/SameSite=Strict, hash sha-256 no banco, rotação a cada uso com detecção de reuso (revoga a família inteira).
**Por quê:** access curto limita janela de exposição; refresh rotativo + detecção de reuso mitiga roubo de token. A revogação de reuso roda em transação separada (REQUIRES_NEW) para commitar antes do 401.

## ADR-014 — Relação criada no aceite; uma relação ativa por usuário (2026-08-12)
**Decisão:** a `Relationship` (e seus 2 membros) é criada **no momento do aceite**, não no envio do convite. A `Invitation` é independente até então (`relationship_id` nulo). Um usuário só pode estar em **uma relação ativa**, garantido por índice único parcial `ux_member_active_user` (`WHERE status='ACTIVE'`).
**Por quê:** evita relações "de um membro só" órfãs e simplifica os estados. O índice parcial garante a invariante no banco (defesa contra corrida), além da checagem no serviço.
**Autorização:** `RelationshipService.isActiveMember(userId, relationshipId)` e `activeRelationshipId(userId)` são a base da autorização por contexto das próximas fases (dados SHARED exigem membership ativa).

## ADR-011 — Maven Wrapper
**Decisão:** versionar `./mvnw` (Maven 3.9.16).
**Por quê:** build reproduzível em qualquer máquina/CI sem instalar Maven.
