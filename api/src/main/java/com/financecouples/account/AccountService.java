package com.financecouples.account;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financecouples.account.dto.CreateAccountRequest;
import com.financecouples.account.dto.UpdateAccountRequest;
import com.financecouples.common.Context;
import com.financecouples.common.ContextAuthorization;
import com.financecouples.common.error.ApiException;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final ContextAuthorization authz;

    public AccountService(AccountRepository accounts, ContextAuthorization authz) {
        this.accounts = accounts;
        this.authz = authz;
    }

    private static BigDecimal money(BigDecimal v) {
        return (v == null ? BigDecimal.ZERO : v).setScale(4, RoundingMode.HALF_EVEN);
    }

    private static String currency(String c) {
        return c == null || c.isBlank() ? "BRL" : c.toUpperCase(Locale.ROOT);
    }

    @Transactional
    public Account create(UUID userId, CreateAccountRequest req) {
        BigDecimal initial = money(req.initialBalance());
        String curr = currency(req.currency());
        Account account = switch (req.context()) {
            case PERSONAL -> Account.personal(userId, req.name(), req.type(), initial, curr);
            case SHARED -> Account.shared(
                    authz.requireActiveRelationship(userId), req.name(), req.type(), initial, curr);
        };
        return accounts.save(account);
    }

    /** Contas visíveis: pessoais do usuário + conjuntas da relação ativa. */
    @Transactional(readOnly = true)
    public List<Account> list(UUID userId) {
        List<Account> result = new ArrayList<>(
                accounts.findByContextAndOwnerUserId(Context.PERSONAL, userId));
        authz.activeRelationshipId(userId).ifPresent(relId ->
                result.addAll(accounts.findByContextAndRelationshipId(Context.SHARED, relId)));
        return result;
    }

    @Transactional(readOnly = true)
    public Account get(UUID userId, UUID accountId) {
        Account account = accounts.findById(accountId)
                .orElseThrow(() -> ApiException.notFound("Conta não encontrada."));
        authz.requireAccess(userId, account.getContext(), account.getOwnerUserId(), account.getRelationshipId());
        return account;
    }

    @Transactional
    public Account update(UUID userId, UUID accountId, UpdateAccountRequest req) {
        Account account = get(userId, accountId);
        if (req.name() != null) {
            account.setName(req.name());
        }
        if (req.type() != null) {
            account.setType(req.type());
        }
        if (req.status() != null) {
            account.setStatus(req.status());
        }
        return accounts.save(account);
    }

    /** "Exclusão" = arquivamento (soft), para preservar histórico financeiro. */
    @Transactional
    public void archive(UUID userId, UUID accountId) {
        Account account = get(userId, accountId);
        account.setStatus(AccountStatus.ARCHIVED);
        accounts.save(account);
    }
}
