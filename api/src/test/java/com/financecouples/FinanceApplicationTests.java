package com.financecouples;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Smoke test da Fase 1.
 *
 * <p>Sobe um Postgres real via Testcontainers, garante que o contexto Spring
 * carrega (o que executa as migrations Flyway contra o banco) e que o endpoint
 * {@code /health} responde. Valida toda a fiação de infraestrutura de ponta a ponta.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
// disabledWithoutDocker: se o Testcontainers não conseguir falar com o Docker
// (ex.: named pipe do Docker Desktop no Windows com engine muito novo), a
// classe é PULADA em vez de falhar o build. Na CI (Linux, socket unix) roda normal.
@Testcontainers(disabledWithoutDocker = true)
class FinanceApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        // Segredo de teste (>= 32 bytes) para o JwtService subir no contexto.
        registry.add("app.auth.jwt-secret",
                () -> "test-only-secret-0123456789-abcdefghijklmnop");
    }

    @Autowired
    MockMvc mockMvc;

    @Test
    void contextLoadsAndMigrationsRun() {
        // Se chegou aqui, o contexto subiu e o Flyway rodou a V1 contra o Postgres.
        assertThat(postgres.isRunning()).isTrue();
    }

    @Test
    void healthEndpointRespondsUp() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("finance-api"));
    }
}
