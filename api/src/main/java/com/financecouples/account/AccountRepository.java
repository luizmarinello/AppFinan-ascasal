package com.financecouples.account;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.financecouples.common.Context;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    List<Account> findByContextAndOwnerUserId(Context context, UUID ownerUserId);

    List<Account> findByContextAndRelationshipId(Context context, UUID relationshipId);
}
