package com.financecouples.account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.financecouples.common.Context;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "account")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Context context;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "relationship_id")
    private UUID relationshipId;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountType type;

    @Column(name = "initial_balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal initialBalance = BigDecimal.ZERO;

    @Column(nullable = false, length = 3)
    private String currency = "BRL";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Account() {
    }

    /** Conta PESSOAL (dono é o usuário). */
    public static Account personal(UUID ownerUserId, String name, AccountType type,
            BigDecimal initialBalance, String currency) {
        Account a = new Account();
        a.context = Context.PERSONAL;
        a.ownerUserId = ownerUserId;
        a.name = name;
        a.type = type;
        a.initialBalance = initialBalance;
        a.currency = currency;
        return a;
    }

    /** Conta CONJUNTA (pertence à relação). */
    public static Account shared(UUID relationshipId, String name, AccountType type,
            BigDecimal initialBalance, String currency) {
        Account a = new Account();
        a.context = Context.SHARED;
        a.relationshipId = relationshipId;
        a.name = name;
        a.type = type;
        a.initialBalance = initialBalance;
        a.currency = currency;
        return a;
    }

    public UUID getId() {
        return id;
    }

    public Context getContext() {
        return context;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public UUID getRelationshipId() {
        return relationshipId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public String getCurrency() {
        return currency;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
