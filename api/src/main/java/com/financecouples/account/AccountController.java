package com.financecouples.account;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.financecouples.account.dto.AccountResponse;
import com.financecouples.account.dto.CreateAccountRequest;
import com.financecouples.account.dto.UpdateAccountRequest;
import com.financecouples.auth.AuthPrincipal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/accounts")
@Tag(name = "Accounts", description = "Contas financeiras (pessoais e conjuntas)")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma conta (PERSONAL ou SHARED)")
    public AccountResponse create(@AuthenticationPrincipal AuthPrincipal me,
            @Valid @RequestBody CreateAccountRequest req) {
        return AccountResponse.from(service.create(me.userId(), req));
    }

    @GetMapping
    @Operation(summary = "Lista contas visíveis (pessoais + conjuntas da relação)")
    public List<AccountResponse> list(@AuthenticationPrincipal AuthPrincipal me) {
        return service.list(me.userId()).stream().map(AccountResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha uma conta (autorização por contexto)")
    public AccountResponse get(@AuthenticationPrincipal AuthPrincipal me, @PathVariable UUID id) {
        return AccountResponse.from(service.get(me.userId(), id));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualiza uma conta")
    public AccountResponse update(@AuthenticationPrincipal AuthPrincipal me, @PathVariable UUID id,
            @Valid @RequestBody UpdateAccountRequest req) {
        return AccountResponse.from(service.update(me.userId(), id, req));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Arquiva uma conta (soft delete)")
    public ResponseEntity<Void> archive(@AuthenticationPrincipal AuthPrincipal me, @PathVariable UUID id) {
        service.archive(me.userId(), id);
        return ResponseEntity.noContent().build();
    }
}
