package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.AuthService;
import com.intellitask.infrastructure.dto.ApiResponse;
import com.intellitask.infrastructure.dto.auth.AuthResponse;
import com.intellitask.infrastructure.dto.auth.LoginRequest;
import com.intellitask.infrastructure.dto.auth.RefreshTokenRequest;
import com.intellitask.infrastructure.dto.auth.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "认证管理", description = "用户注册、登录、Token 管理接口")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(
        summary = "用户注册",
        description = "注册新用户，成功后返回 JWT Token"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "注册成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "用户名或邮箱已存在"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "服务器错误")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Parameter(description = "注册信息", required = true)
            @Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求：{}", request.getUsername());
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(201).body(ApiResponse.success(response));
    }

    @PostMapping("/login")
    @Operation(
        summary = "用户登录",
        description = "使用用户名和密码登录，返回 JWT Token"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "登录成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "用户名或密码错误"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "服务器错误")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Parameter(description = "登录凭证", required = true)
            @Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求：{}", request.getUsername());
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/refresh")
    @Operation(
        summary = "刷新 Token",
        description = "使用 Refresh Token 获取新的 Access Token"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "刷新成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Refresh Token 无效或已过期"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "服务器错误")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Parameter(description = "Refresh Token", required = true)
            @Valid @RequestBody RefreshTokenRequest request) {
        log.info("刷新令牌请求");
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/logout")
    @Operation(
        summary = "用户登出",
        description = "登出当前用户，使 Token 失效"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "登出成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未授权")
    })
    public ResponseEntity<ApiResponse<Void>> logout(Authentication authentication) {
        String username = authentication.getName();
        log.info("用户登出请求：{}", username);
        authService.logout(username);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
