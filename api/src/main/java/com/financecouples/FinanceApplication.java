package com.financecouples;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API do app financeiro para casais.
 *
 * <p>Fase 1 (infra): apenas sobe a aplicação, conecta no Postgres,
 * roda as migrations do Flyway e expõe um endpoint de saúde.
 * Autenticação, autorização e domínio financeiro entram nas fases seguintes.</p>
 */
@SpringBootApplication
public class FinanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceApplication.class, args);
    }
}
