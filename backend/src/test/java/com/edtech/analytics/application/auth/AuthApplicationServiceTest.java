package com.edtech.analytics.application.auth;

import com.edtech.analytics.application.common.UnauthorizedException;
import com.edtech.analytics.domain.auth.RefreshToken;
import com.edtech.analytics.domain.auth.RefreshTokenRepository;
import com.edtech.analytics.domain.auth.User;
import com.edtech.analytics.domain.auth.UserRole;
import com.edtech.analytics.infrastructure.security.AppJwtProperties;
import com.edtech.analytics.infrastructure.security.JwtService;
import com.edtech.analytics.infrastructure.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private AppJwtProperties jwtProperties;

    @InjectMocks
    private AuthApplicationService service;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Admin");
        user.setEmail("admin@mail.com");
        user.setRole(UserRole.ADMIN);
    }

    @Test
    void shouldLoginAndReturnTokens() {
        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(new UserPrincipal(user));
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.generateAccessToken(user)).thenReturn("jwt-access");
        when(jwtProperties.accessTokenExpirationMs()).thenReturn(900000L);
        when(jwtProperties.refreshTokenExpirationMs()).thenReturn(604800000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> {
            RefreshToken token = invocation.getArgument(0);
            token.setId(99L);
            return token;
        });

        AuthResponseDto response = service.login(new LoginRequestDto("admin@mail.com", "password"));

        assertEquals("jwt-access", response.accessToken());
        assertNotNull(response.refreshToken());
        verify(refreshTokenRepository).revokeByUserId(1L);
    }

    @Test
    void shouldThrowUnauthorizedWhenInvalidCredentials() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThrows(UnauthorizedException.class, () -> service.login(new LoginRequestDto("x@y.com", "bad")));
    }

    @Test
    void shouldRefreshToken() {
        RefreshToken stored = new RefreshToken();
        stored.setToken("old-token");
        stored.setUser(user);
        stored.setRevoked(false);
        stored.setExpiresAt(LocalDateTime.now().plusDays(1));

        when(refreshTokenRepository.findByToken("old-token")).thenReturn(Optional.of(stored));
        when(jwtService.generateAccessToken(user)).thenReturn("new-access");
        when(jwtProperties.accessTokenExpirationMs()).thenReturn(900000L);
        when(jwtProperties.refreshTokenExpirationMs()).thenReturn(604800000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponseDto response = service.refresh(new RefreshTokenRequestDto("old-token"));

        assertEquals("new-access", response.accessToken());
    }

    @Test
    void shouldThrowUnauthorizedWhenRefreshTokenExpired() {
        RefreshToken stored = new RefreshToken();
        stored.setToken("old-token");
        stored.setUser(user);
        stored.setRevoked(false);
        stored.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(refreshTokenRepository.findByToken("old-token")).thenReturn(Optional.of(stored));

        assertThrows(UnauthorizedException.class, () -> service.refresh(new RefreshTokenRequestDto("old-token")));
    }
}
