package com.financecouples.relationship;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.financecouples.auth.AuthPrincipal;
import com.financecouples.relationship.dto.CreateInvitationRequest;
import com.financecouples.relationship.dto.InvitationResponse;
import com.financecouples.relationship.dto.RelationshipResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/relationships")
@Tag(name = "Relationships", description = "Convites e relação entre usuários")
public class RelationshipController {

    private final RelationshipService service;

    public RelationshipController(RelationshipService service) {
        this.service = service;
    }

    @PostMapping("/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Envia um convite de relação")
    public InvitationResponse invite(@AuthenticationPrincipal AuthPrincipal me,
            @Valid @RequestBody CreateInvitationRequest req) {
        return service.createInvitation(me.userId(), me.email(), req.inviteeEmail());
    }

    @GetMapping("/invitations")
    @Operation(summary = "Lista convites (box=received|sent)")
    public List<InvitationResponse> invitations(@AuthenticationPrincipal AuthPrincipal me,
            @RequestParam(defaultValue = "received") String box) {
        return "sent".equalsIgnoreCase(box)
                ? service.listSent(me.userId(), me.email())
                : service.listReceived(me.email());
    }

    @PostMapping("/invitations/{id}/accept")
    @Operation(summary = "Aceita um convite (cria a relação)")
    public RelationshipResponse accept(@AuthenticationPrincipal AuthPrincipal me,
            @PathVariable UUID id) {
        return service.accept(me.userId(), me.email(), id);
    }

    @PostMapping("/invitations/{id}/decline")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Recusa um convite")
    public void decline(@AuthenticationPrincipal AuthPrincipal me, @PathVariable UUID id) {
        service.decline(me.email(), id);
    }

    @PostMapping("/invitations/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancela um convite enviado")
    public void cancel(@AuthenticationPrincipal AuthPrincipal me, @PathVariable UUID id) {
        service.cancel(me.userId(), id);
    }

    @GetMapping("/me")
    @Operation(summary = "Relação ativa do usuário")
    public RelationshipResponse current(@AuthenticationPrincipal AuthPrincipal me) {
        return service.current(me.userId());
    }

    @PostMapping("/{id}/end")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Encerra a relação (freeze; preserva histórico)")
    public void end(@AuthenticationPrincipal AuthPrincipal me, @PathVariable UUID id) {
        service.end(me.userId(), id);
    }
}
