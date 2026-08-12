package com.financecouples.account.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.financecouples.account.Account;

public record AccountResponse(
        UUID id,
        String context,
        UUID ownerUserId,
        UUID relationshipId,
        String name,
        String type,
        BigDecimal initialBalance,
        String currency,
        String status,
        Instant createdAt) {

    public static AccountResponse from(Account a) {
        return new AccountResponse(
                a.getId(), a.getContext().name(), a.getOwnerUserId(), a.getRelationshipId(),
                a.getName(), a.getType().name(), a.getInitialBalance(), a.getCurrency(),
                a.getStatus().name(), a.getCreatedAt());
    }
}
