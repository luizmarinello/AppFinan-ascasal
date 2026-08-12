package com.financecouples.user;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financecouples.auth.token.RefreshTokenRepository;
import com.financecouples.common.error.ApiException;
import com.financecouples.user.dto.UpdateProfileRequest;

@Service
public class UserService {

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;

    public UserService(UserRepository users, RefreshTokenRepository refreshTokens) {
        this.users = users;
        this.refreshTokens = refreshTokens;
    }

    public User getActive(UUID id) {
        return users.findById(id)
                .filter(u -> u.getStatus() != UserStatus.DELETED)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado."));
    }

    @Transactional
    public User updateProfile(UUID id, UpdateProfileRequest req) {
        User user = getActive(id);
        if (req.name() != null) {
            user.setName(req.name());
        }
        if (req.photoUrl() != null) {
            user.setPhotoUrl(req.photoUrl());
        }
        if (req.currency() != null) {
            user.setCurrency(req.currency());
        }
        if (req.locale() != null) {
            user.setLocale(req.locale());
        }
        if (req.timezone() != null) {
            user.setTimezone(req.timezone());
        }
        return users.save(user);
    }

    /** Exclusão de conta = soft delete + revogação das sessões. */
    @Transactional
    public void softDelete(UUID id) {
        User user = getActive(id);
        user.setStatus(UserStatus.DELETED);
        users.save(user);
        refreshTokens.revokeAllForUser(id);
    }
}
