package com.financecouples.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import com.financecouples.common.error.ApiException;

/**
 * Rate limiting simples (janela fixa, em memória, por instância). Suficiente para
 * proteger endpoints sensíveis (login/registro/recuperação) no MVP. Para produção
 * multi-instância, migrar para um store compartilhado (ex.: Redis/bucket4j).
 */
@Component
public class RateLimiter {

    private record Window(Instant start, AtomicInteger count) {
    }

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    /** Registra uma tentativa para {@code key}; lança 429 se exceder o limite na janela. */
    public void check(String key, int maxRequests, Duration window) {
        Instant now = Instant.now();
        Window w = windows.compute(key, (k, current) -> {
            if (current == null || now.isAfter(current.start().plus(window))) {
                return new Window(now, new AtomicInteger(0));
            }
            return current;
        });
        if (w.count().incrementAndGet() > maxRequests) {
            throw ApiException.tooManyRequests("Muitas tentativas. Tente novamente mais tarde.");
        }
    }
}
