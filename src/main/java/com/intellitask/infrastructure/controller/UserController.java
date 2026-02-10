package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.UserService;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.AppSettings;
import com.intellitask.infrastructure.dto.ApiResponse;
import com.intellitask.infrastructure.dto.UserProfileDTO;
import com.intellitask.infrastructure.dto.AppSettingsDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class UserController {
    
    @Autowired
    private UserService userService;

    @PostMapping("/user_profiles")
    @PreAuthorize("hasAuthority('user:update') or #userProfileDTO.id == authentication.principal.id")
    public ResponseEntity<ApiResponse<UserProfile>> upsertUserProfile(@Valid @RequestBody UserProfileDTO userProfileDTO) {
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
    public ResponseEntity<ApiResponse<UserProfile>> getUserProfile(@PathVariable String userId) {
        UserProfile userProfile = userService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(userProfile));
    }
    
    @PutMapping("/app_settings")
    @PreAuthorize("hasAuthority('user:update') or #appSettingsDTO.id == authentication.principal.id")
    public ResponseEntity<ApiResponse<AppSettings>> updateAppSettings(@Valid @RequestBody AppSettingsDTO appSettingsDTO) {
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
