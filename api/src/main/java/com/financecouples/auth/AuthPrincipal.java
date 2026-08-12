package com.financecouples.auth;

import java.util.UUID;

/** Identidade do usuário autenticado, extraída do access token. */
public record AuthPrincipal(UUID userId, String email) {
}
