package com.financecouples.user.dto;

import jakarta.validation.constraints.Size;

/** Atualização parcial de perfil. Campos nulos são ignorados. */
public record UpdateProfileRequest(
        @Size(max = 120) String name,
        @Size(max = 500) String photoUrl,
        @Size(min = 3, max = 3) String currency,
        @Size(max = 10) String locale,
        @Size(max = 64) String timezone) {
}
