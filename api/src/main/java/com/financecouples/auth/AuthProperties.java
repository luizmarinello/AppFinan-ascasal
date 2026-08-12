package com.financecouples.auth;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurações de autenticação (prefixo {@code app.auth}).
 * O segredo do JWT vem do ambiente (JWT_SECRET) — nunca versionado.
 */
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    /** Segredo HMAC do access token. Deve ter >= 32 bytes. Obrigatório. */
    private String jwtSecret;

    /** Validade do access token. */
    private Duration accessTtl = Duration.ofMinutes(15);

    /** Validade do refresh token. */
    private Duration refreshTtl = Duration.ofDays(30);

    /** Validade do token de recuperação de senha. */
    private Duration resetTtl = Duration.ofMinutes(30);

    /** Nome do cookie httpOnly que carrega o refresh token. */
    private String cookieName = "refresh_token";

    /** Marca o cookie como Secure (true em produção com HTTPS). */
    private boolean cookieSecure = false;

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public Duration getAccessTtl() {
        return accessTtl;
    }

    public void setAccessTtl(Duration accessTtl) {
        this.accessTtl = accessTtl;
    }

    public Duration getRefreshTtl() {
        return refreshTtl;
    }

    public void setRefreshTtl(Duration refreshTtl) {
        this.refreshTtl = refreshTtl;
    }

    public Duration getResetTtl() {
        return resetTtl;
    }

    public void setResetTtl(Duration resetTtl) {
        this.resetTtl = resetTtl;
    }

    public String getCookieName() {
        return cookieName;
    }

    public void setCookieName(String cookieName) {
        this.cookieName = cookieName;
    }

    public boolean isCookieSecure() {
        return cookieSecure;
    }

    public void setCookieSecure(boolean cookieSecure) {
        this.cookieSecure = cookieSecure;
    }
}
