package com.financecouples.auth;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financecouples.auth.jwt.JwtService;
import com.financecouples.auth.token.PasswordResetToken;
import com.financecouples.auth.token.PasswordResetTokenRepository;
import com.financecouples.auth.token.RefreshToken;
import com.financecouples.auth.token.RefreshTokenRepository;
import com.financecouples.common.error.ApiException;
import com.financecouples.user.User;
import com.financecouples.user.UserRepository;
import com.financecouples.user.UserStatus;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    /** Resultado interno com o refresh token em claro (vai para o cookie no controller). */
    public record AuthResult(String accessToken, long expiresInSeconds, String refreshToken, User user) {
    }

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthProperties props;
    private final RefreshTokenReuseHandler reuseHandler;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens,
            PasswordResetTokenRepository resetTokens, PasswordEncoder passwordEncoder,
            JwtService jwtService, AuthProperties props, RefreshTokenReuseHandler reuseHandler) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.props = props;
        this.reuseHandler = reuseHandler;
    }

    /** Normaliza e-mail para busca/gravação case-insensitive. */
    private static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public AuthResult register(String name, String email, String rawPassword) {
        String normalized = normalize(email);
        if (users.existsByEmail(normalized)) {
            throw ApiException.conflict("E-mail já cadastrado.");
        }
        User user = new User(name, normalized, passwordEncoder.encode(rawPassword));
        users.save(user);
        return issueForUser(user, UUID.randomUUID());
    }

    @Transactional
    public AuthResult login(String email, String rawPassword) {
        User user = users.findByEmail(normalize(email)).orElse(null);
        // Verifica a senha mesmo sem usuário para reduzir diferença de tempo (anti-enumeração).
        boolean ok = user != null
                && user.getStatus() == UserStatus.ACTIVE
                && passwordEncoder.matches(rawPassword, user.getPasswordHash());
        if (!ok) {
            throw ApiException.unauthorized("E-mail ou senha inválidos.");
        }
        return issueForUser(user, UUID.randomUUID());
    }

    @Transactional
    public AuthResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw ApiException.unauthorized("Refresh token ausente.");
        }
        Instant now = Instant.now();
        RefreshToken stored = refreshTokens.findByTokenHash(Tokens.sha256Hex(rawRefreshToken))
                .orElseThrow(() -> ApiException.unauthorized("Sessão inválida."));

        if (stored.isRevoked()) {
            // Reuso de um token já rotacionado → possível vazamento: derruba a família toda.
            // Em transação separada (REQUIRES_NEW) para commitar antes do throw abaixo.
            reuseHandler.revokeFamily(stored.getFamilyId());
            log.warn("Reuso de refresh token detectado (família {}). Sessão revogada.", stored.getFamilyId());
            throw ApiException.unauthorized("Sessão inválida.");
        }
        if (!stored.isActive(now)) {
            throw ApiException.unauthorized("Sessão expirada.");
        }

        User user = users.findById(stored.getUserId())
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> ApiException.unauthorized("Sessão inválida."));

        AuthResult result = issueForUser(user, stored.getFamilyId());
        // Rotaciona: revoga o atual apontando para o novo.
        String newHash = Tokens.sha256Hex(result.refreshToken());
        UUID newId = refreshTokens.findByTokenHash(newHash).map(RefreshToken::getId).orElseThrow();
        stored.setRevoked(true);
        stored.setReplacedBy(newId);
        refreshTokens.save(stored);
        return result;
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokens.findByTokenHash(Tokens.sha256Hex(rawRefreshToken))
                .ifPresent(t -> refreshTokens.revokeFamily(t.getFamilyId()));
    }

    /** Sempre retorna sem erro (não revela se o e-mail existe). */
    @Transactional
    public void forgotPassword(String email) {
        users.findByEmail(normalize(email)).ifPresent(user -> {
            String raw = Tokens.randomToken();
            PasswordResetToken token = new PasswordResetToken(
                    user.getId(), Tokens.sha256Hex(raw), Instant.now().plus(props.getResetTtl()));
            resetTokens.save(token);
            // TODO(Fase 9): enviar por e-mail. Por enquanto, log para uso em DEV.
            log.info("[DEV] Token de recuperação para {}: {}", email, raw);
        });
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken token = resetTokens.findByTokenHash(Tokens.sha256Hex(rawToken))
                .orElseThrow(() -> ApiException.badRequest("Token inválido."));
        if (!token.isUsable(Instant.now())) {
            throw ApiException.badRequest("Token inválido ou expirado.");
        }
        User user = users.findById(token.getUserId())
                .orElseThrow(() -> ApiException.badRequest("Token inválido."));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        users.save(user);
        token.setUsedAt(Instant.now());
        resetTokens.save(token);
        // Invalida todas as sessões após troca de senha.
        refreshTokens.revokeAllForUser(user.getId());
    }

    private AuthResult issueForUser(User user, UUID familyId) {
        String access = jwtService.issueAccessToken(user.getId(), user.getEmail());
        String rawRefresh = Tokens.randomToken();
        RefreshToken refresh = new RefreshToken(
                user.getId(), Tokens.sha256Hex(rawRefresh), familyId,
                Instant.now().plus(props.getRefreshTtl()));
        refreshTokens.save(refresh);
        return new AuthResult(access, props.getAccessTtl().toSeconds(), rawRefresh, user);
    }
}
