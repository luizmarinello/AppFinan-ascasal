package com.financecouples.auth;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financecouples.auth.AuthService.AuthResult;
import com.financecouples.auth.dto.ForgotPasswordRequest;
import com.financecouples.auth.dto.LoginRequest;
import com.financecouples.auth.dto.RegisterRequest;
import com.financecouples.auth.dto.ResetPasswordRequest;
import com.financecouples.auth.dto.TokenResponse;
import com.financecouples.user.dto.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Cadastro, login e sessão")
public class AuthController {

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final AuthService authService;
    private final RateLimiter rateLimiter;
    private final AuthProperties props;

    public AuthController(AuthService authService, RateLimiter rateLimiter, AuthProperties props) {
        this.authService = authService;
        this.rateLimiter = rateLimiter;
        this.props = props;
    }

    @PostMapping("/register")
    @Operation(summary = "Cria uma conta e já autentica")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest req,
            HttpServletRequest http) {
        rateLimiter.check("register:" + clientIp(http), 10, WINDOW);
        AuthResult result = authService.register(req.name(), req.email(), req.password());
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken()).toString())
                .body(toResponse(result));
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica e devolve access token + cookie de refresh")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req,
            HttpServletRequest http) {
        rateLimiter.check("login:" + clientIp(http), 10, WINDOW);
        AuthResult result = authService.login(req.email(), req.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken()).toString())
                .body(toResponse(result));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotaciona o refresh token e emite novo access token")
    public ResponseEntity<TokenResponse> refresh(HttpServletRequest http) {
        AuthResult result = authService.refresh(readRefreshCookie(http));
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(result.refreshToken()).toString())
                .body(toResponse(result));
    }

    @PostMapping("/logout")
    @Operation(summary = "Encerra a sessão e limpa o cookie de refresh")
    public ResponseEntity<Void> logout(HttpServletRequest http) {
        authService.logout(readRefreshCookie(http));
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearedRefreshCookie().toString())
                .build();
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicita recuperação de senha (sempre 200)")
    public ResponseEntity<Map<String, String>> forgot(@Valid @RequestBody ForgotPasswordRequest req,
            HttpServletRequest http) {
        rateLimiter.check("forgot:" + clientIp(http), 5, WINDOW);
        authService.forgotPassword(req.email());
        return ResponseEntity.ok(Map.of("message",
                "Se o e-mail existir, enviaremos instruções de recuperação."));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Redefine a senha usando o token de recuperação")
    public ResponseEntity<Map<String, String>> reset(@Valid @RequestBody ResetPasswordRequest req,
            HttpServletRequest http) {
        rateLimiter.check("reset:" + clientIp(http), 10, WINDOW);
        authService.resetPassword(req.token(), req.newPassword());
        return ResponseEntity.ok(Map.of("message", "Senha redefinida com sucesso."));
    }

    // ---- helpers ----

    private TokenResponse toResponse(AuthResult r) {
        return TokenResponse.bearer(r.accessToken(), r.expiresInSeconds(), UserResponse.from(r.user()));
    }

    private ResponseCookie refreshCookie(String value) {
        return baseCookie(value).maxAge(props.getRefreshTtl()).build();
    }

    private ResponseCookie clearedRefreshCookie() {
        return baseCookie("").maxAge(0).build();
    }

    private ResponseCookie.ResponseCookieBuilder baseCookie(String value) {
        return ResponseCookie.from(props.getCookieName(), value)
                .httpOnly(true)
                .secure(props.isCookieSecure())
                .sameSite("Strict")
                .path("/auth");
    }

    private String readRefreshCookie(HttpServletRequest http) {
        if (http.getCookies() == null) {
            return null;
        }
        for (Cookie c : http.getCookies()) {
            if (props.getCookieName().equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }

    private String clientIp(HttpServletRequest http) {
        String fwd = http.getHeader("X-Forwarded-For");
        if (fwd != null && !fwd.isBlank()) {
            return fwd.split(",")[0].trim();
        }
        return http.getRemoteAddr();
    }
}
