package com.intellitask.application.service;

import com.intellitask.domain.model.User;
import com.intellitask.infrastructure.dto.auth.AuthResponse;
import com.intellitask.infrastructure.dto.auth.LoginRequest;
import com.intellitask.infrastructure.dto.auth.RefreshTokenRequest;
import com.intellitask.infrastructure.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String username);
}
