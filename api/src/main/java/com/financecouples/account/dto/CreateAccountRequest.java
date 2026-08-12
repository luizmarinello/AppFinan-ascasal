package com.financecouples.account.dto;

import java.math.BigDecimal;

import com.financecouples.account.AccountType;
import com.financecouples.common.Context;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank @Size(max = 120) String name,
        @NotNull AccountType type,
        @NotNull Context context,
        BigDecimal initialBalance,
        @Size(min = 3, max = 3) String currency) {
}
