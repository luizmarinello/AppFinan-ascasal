package com.financecouples.common.web;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Endpoint de saúde "leve" (liveness) exigido pela arquitetura (seção 50).
 *
 * <p>Responde rápido, sem tocar em recursos externos, para load balancers e
 * checagens de disponibilidade. A saúde "profunda" (banco, disco, etc.) fica
 * em {@code /actuator/health}, fornecida pelo Spring Boot Actuator.</p>
 */
@RestController
@Tag(name = "Health", description = "Disponibilidade da API")
public class HealthController {

    private final String appName;

    public HealthController(@Value("${spring.application.name:finance-api}") String appName) {
        this.appName = appName;
    }

    @GetMapping("/health")
    @Operation(summary = "Liveness da API")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", appName,
                "timestamp", Instant.now().toString()
        );
    }
}
