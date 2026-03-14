package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.UserService;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.AppSettings;
import com.intellitask.infrastructure.dto.ApiResponse;
import com.intellitask.infrastructure.dto.UserProfileDTO;
import com.intellitask.infrastructure.dto.AppSettingsDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "用户管理", description = "用户信息、设置管理接口")
public class UserController {
    
    @Autowired
    private UserService userService;

    @PostMapping("/user_profiles")
    @PreAuthorize("hasAuthority('user:update') or #userProfileDTO.id == authentication.principal.id")
    @Operation(summary = "创建/更新用户资料", description = "创建或更新用户个人信息")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "创建成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数无效"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<UserProfile>> upsertUserProfile(
            @Parameter(description = "用户资料信息", required = true) @Valid @RequestBody UserProfileDTO userProfileDTO) {
        UserProfile userProfile = UserProfile.builder()
                .id(userProfileDTO.getId())
                .nickname(userProfileDTO.getNickname())
                .avatar(userProfileDTO.getAvatar())
                .grade(userProfileDTO.getGrade())
                .school(userProfileDTO.getSchool())
                .build();
        
        UserProfile updatedUser = userService.upsertUserProfile(userProfile);
        return ResponseEntity.status(201).body(ApiResponse.success(updatedUser));
    }
    
    @GetMapping("/user_profiles/{userId}")
    @PreAuthorize("hasAuthority('user:read') or #userId == authentication.principal.id")
    @Operation(summary = "获取用户资料", description = "获取指定用户的个人信息")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "获取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<UserProfile>> getUserProfile(
            @Parameter(description = "用户 ID", required = true) @PathVariable String userId) {
        UserProfile userProfile = userService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(userProfile));
    }
    
    @PutMapping("/app_settings")
    @PreAuthorize("hasAuthority('user:update') or #appSettingsDTO.id == authentication.principal.id")
    @Operation(summary = "更新应用设置", description = "更新用户的应用设置 (API 密钥、偏好设置等)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "更新成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数无效"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<ApiResponse<AppSettings>> updateAppSettings(
            @Parameter(description = "应用设置信息", required = true) @Valid @RequestBody AppSettingsDTO appSettingsDTO) {
        AppSettings appSettings = AppSettings.builder()
                .id(appSettingsDTO.getId())
                .aiProvider(appSettingsDTO.getAiProvider())
                .geminiApiKey(appSettingsDTO.getGeminiApiKey())
                .supabaseUrl(appSettingsDTO.getSupabaseUrl())
                .supabaseKey(appSettingsDTO.getSupabaseKey())
                .settings(appSettingsDTO.getSettings())
                .build();
        
        AppSettings updatedSettings = userService.updateAppSettings(appSettings);
        return ResponseEntity.ok(ApiResponse.success(updatedSettings));
    }
    
    @GetMapping("/app_settings")
    @PreAuthorize("hasAuthority('user:read') or #id == authentication.principal.id")
    public ResponseEntity<ApiResponse<AppSettings>> getAppSettings(@RequestParam String id) {
        AppSettings appSettings = userService.getAppSettings(id);
        return ResponseEntity.ok(ApiResponse.success(appSettings));
    }
}
