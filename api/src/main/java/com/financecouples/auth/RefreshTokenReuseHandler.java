package com.financecouples.auth;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.financecouples.auth.token.RefreshTokenRepository;

/**
 * Revogação de família de refresh tokens ao detectar reuso.
 *
 * <p>Fica num bean separado e usa {@code REQUIRES_NEW} de propósito: o
 * {@code refresh()} lança 401 logo após detectar o reuso, e essa exceção faria
 * rollback da transação corrente. Numa transação nova, a revogação é
 * <b>commitada</b> antes do throw — garantindo que a sessão comprometida caia.</p>
 */
@Component
public class RefreshTokenReuseHandler {

    private final RefreshTokenRepository refreshTokens;

    public RefreshTokenReuseHandler(RefreshTokenRepository refreshTokens) {
        this.refreshTokens = refreshTokens;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeFamily(UUID familyId) {
        refreshTokens.revokeFamily(familyId);
    }
}
