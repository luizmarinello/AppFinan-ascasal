package com.financecouples.user;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.financecouples.auth.AuthPrincipal;
import com.financecouples.user.dto.UpdateProfileRequest;
import com.financecouples.user.dto.UserResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/me")
@Tag(name = "Me", description = "Perfil do usuário autenticado")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Dados do usuário autenticado")
    public UserResponse me(@AuthenticationPrincipal AuthPrincipal principal) {
        return UserResponse.from(userService.getActive(principal.userId()));
    }

    @PatchMapping
    @Operation(summary = "Atualiza o perfil")
    public UserResponse update(@AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest req) {
        return UserResponse.from(userService.updateProfile(principal.userId(), req));
    }

    @DeleteMapping
    @Operation(summary = "Exclui a conta (soft delete)")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthPrincipal principal) {
        userService.softDelete(principal.userId());
        return ResponseEntity.noContent().build();
    }
}
