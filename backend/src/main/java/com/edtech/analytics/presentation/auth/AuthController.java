package com.edtech.analytics.presentation.auth;

import com.edtech.analytics.application.auth.AuthApplicationService;
import com.edtech.analytics.application.auth.AuthResponseDto;
import com.edtech.analytics.application.auth.LoginRequestDto;
import com.edtech.analytics.application.auth.RefreshTokenRequestDto;
import com.edtech.analytics.presentation.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthApplicationService authApplicationService;

    public AuthController(AuthApplicationService authApplicationService) {
        this.authApplicationService = authApplicationService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ApiResponse.ok(authApplicationService.login(request), "Login realizado com sucesso");
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponseDto> refresh(@Valid @RequestBody RefreshTokenRequestDto request) {
        return ApiResponse.ok(authApplicationService.refresh(request), "Token atualizado com sucesso");
    }
}
