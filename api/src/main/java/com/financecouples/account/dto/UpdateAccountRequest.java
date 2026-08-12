package com.financecouples.account.dto;

import com.financecouples.account.AccountStatus;
import com.financecouples.account.AccountType;

import jakarta.validation.constraints.Size;

/** Atualização parcial: campos nulos são ignorados. */
public record UpdateAccountRequest(
        @Size(max = 120) String name,
        AccountType type,
        AccountStatus status) {
}
