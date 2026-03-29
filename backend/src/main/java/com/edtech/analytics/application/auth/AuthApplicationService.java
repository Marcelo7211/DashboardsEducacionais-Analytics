package com.edtech.analytics.application.auth;

import com.edtech.analytics.application.common.UnauthorizedException;
import com.edtech.analytics.domain.auth.RefreshToken;
import com.edtech.analytics.domain.auth.RefreshTokenRepository;
import com.edtech.analytics.domain.auth.User;
import com.edtech.analytics.infrastructure.security.AppJwtProperties;
import com.edtech.analytics.infrastructure.security.JwtService;
import com.edtech.analytics.infrastructure.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthApplicationService {

    private final AuthenticationManager authenticationManager;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final AppJwtProperties jwtProperties;

    public AuthApplicationService(AuthenticationManager authenticationManager,
                                  RefreshTokenRepository refreshTokenRepository,
                                  JwtService jwtService,
                                  AppJwtProperties jwtProperties) {
        this.authenticationManager = authenticationManager;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public AuthResponseDto login(LoginRequestDto request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
            User user = ((UserPrincipal) authentication.getPrincipal()).getUser();
            return buildTokenResponse(user);
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Credenciais inválidas");
        }
    }

    @Transactional
    public AuthResponseDto refresh(RefreshTokenRequestDto request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new UnauthorizedException("Refresh token inválido"));

        if (Boolean.TRUE.equals(refreshToken.getRevoked()) || refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token expirado ou revogado");
        }

        User user = refreshToken.getUser();
        return buildTokenResponse(user);
    }

    private AuthResponseDto buildTokenResponse(User user) {
        refreshTokenRepository.revokeByUserId(user.getId());

        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setRevoked(false);
        refreshToken.setExpiresAt(LocalDateTime.now().plus(Duration.ofMillis(jwtProperties.refreshTokenExpirationMs())));
        RefreshToken savedRefresh = refreshTokenRepository.save(refreshToken);

        return new AuthResponseDto(
                accessToken,
                savedRefresh.getToken(),
                jwtProperties.accessTokenExpirationMs(),
                new UserSessionDto(user.getId(), user.getName(), user.getEmail(), user.getRole().name())
        );
    }
}
