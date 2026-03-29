package com.edtech.analytics.infrastructure.persistence.auth;

import com.edtech.analytics.domain.auth.RefreshToken;
import com.edtech.analytics.domain.auth.RefreshTokenRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final SpringDataRefreshTokenRepository repository;

    public RefreshTokenRepositoryAdapter(SpringDataRefreshTokenRepository repository) {
        this.repository = repository;
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return repository.save(token);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return repository.findByToken(token);
    }

    @Override
    @Transactional
    public void revokeByUserId(Long userId) {
        repository.revokeByUserId(userId);
    }
}
