# Deploy

## Local

Pré-requisitos: Docker e Java 21 (Maven via `./mvnw`).

```bash
cp .env.example .env
docker compose up -d db          # só o Postgres
cd api && ./mvnw spring-boot:run # API em localhost:8080
```

Tudo em containers:

```bash
docker compose up -d --build
```

- `GET /health` · `GET /actuator/health` · `/swagger-ui.html`

## Produção (baixo custo inicial → crescimento)

| Peça | Sugestão inicial |
|------|------------------|
| API | Host gerenciado de containers (Fly.io / Railway / Render) |
| Banco | Postgres gerenciado com backup automático |
| Web (PWA) | Vercel |
| HTTPS/domínio | TLS gerenciado pelo provedor + domínio próprio |
| Push | Web Push (VAPID); FCM/APNs se migrar p/ Capacitor |

Segredos sempre via ambiente/gerenciador do provedor — nunca no código.

## Backups

- **Frequência:** diária (banco gerenciado).
- **Retenção:** definir (ex.: 7 diários + 4 semanais).
- **Restauração:** procedimento documentado e **testado periodicamente**. Backup não testado não é confiável.

## Observabilidade

- Liveness: `/health`. Saúde profunda: `/actuator/health`.
- Logs estruturados; captura de erros; métricas via Actuator/Micrometer.

## Migrations em produção

Flyway roda no start da API. Deploy = subir nova versão da imagem; migrations pendentes aplicam automaticamente. Migrations são imutáveis e testadas em CI antes.

## Solução de problemas

### `./mvnw verify` pula os testes de integração no Windows

Se o Docker Desktop for muito novo (Engine API ≥ 1.55) o **Testcontainers** pode não
conseguir falar com o daemon pelo *named pipe* do Windows (o docker-java embutido
responde `HTTP 400` no ping). Nesse caso os testes com Testcontainers são
**pulados** (`@Testcontainers(disabledWithoutDocker = true)`) e o build continua verde.

- **Na CI (Linux, socket unix):** os testes rodam normalmente — é o gate real.
- **Validação local alternativa:** o CLI do Docker funciona; valide o stack subindo
  `docker compose up -d db` e rodando a API contra o Postgres (ver seção "Local").
- **Se o Postgres da porta 5432 estiver ocupado** por outro projeto, ajuste
  `POSTGRES_PORT` (ex.: 5433) e `SPRING_DATASOURCE_URL` no `.env`.
- **Correção futura possível:** subir a versão do docker-java/Testcontainers quando
  houver uma compatível com a API do Engine instalado, ou expor o daemon via TCP.
