package com.financecouples.auth.jwt;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.financecouples.auth.AuthPrincipal;
import com.financecouples.auth.AuthProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Emissão e validação do access token (JWT HS256). */
@Service
public class JwtService {

    private final AuthProperties props;
    private final SecretKey key;

    public JwtService(AuthProperties props) {
        this.props = props;
        String secret = props.getJwtSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "app.auth.jwt-secret (env JWT_SECRET) é obrigatório e deve ter >= 32 bytes.");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String issueAccessToken(UUID userId, String email) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim("email", email)
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(now.plus(props.getAccessTtl())))
                .signWith(key)
                .compact();
    }

    /** Valida assinatura/expiração e retorna o principal. Lança {@link JwtException} se inválido. */
    public AuthPrincipal parse(String token) throws JwtException {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new AuthPrincipal(UUID.fromString(claims.getSubject()), claims.get("email", String.class));
    }
}
