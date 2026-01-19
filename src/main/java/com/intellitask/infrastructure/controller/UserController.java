package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.UserService;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.AppSettings;
import com.intellitask.infrastructure.dto.UserProfileDTO;
import com.intellitask.infrastructure.dto.AppSettingsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/rest/v1")
public class UserController {
    
    @Autowired
    private UserService userService;

    /**
     * 创建或更新用户资料
     */
    @PostMapping("/user_profiles")
    public ResponseEntity<UserProfile> upsertUserProfile(@RequestBody UserProfileDTO userProfileDTO) {
        UserProfile userProfile = UserProfile.builder()
                .id(userProfileDTO.getId())
                .nickname(userProfileDTO.getNickname())
                .avatar(userProfileDTO.getAvatar())
                .grade(userProfileDTO.getGrade())
                .build();
        
        UserProfile updatedUser = userService.upsertUserProfile(userProfile);
        return ResponseEntity.status(201).body(updatedUser);
    }
    
    /**
     * 获取用户资料
     */
    @GetMapping("/user_profiles/{userId}")
    public ResponseEntity<UserProfile> getUserProfile(@PathVariable String userId) {
        UserProfile userProfile = userService.getUserProfile(userId);
        return ResponseEntity.ok(userProfile);
    }
    
    /**
     * 更新应用设置
     */
    @PutMapping("/app_settings")
    public ResponseEntity<AppSettings> updateAppSettings(@RequestBody AppSettingsDTO appSettingsDTO) {
        AppSettings appSettings = AppSettings.builder()
                .id(appSettingsDTO.getId())
                .aiProvider(appSettingsDTO.getAiProvider())
                .geminiApiKey(appSettingsDTO.getGeminiApiKey())
                .supabaseUrl(appSettingsDTO.getSupabaseUrl())
                .supabaseKey(appSettingsDTO.getSupabaseKey())
                .build();
        
        AppSettings updatedSettings = userService.updateAppSettings(appSettings);
        return ResponseEntity.ok(updatedSettings);
    }
    
    /**
     * 获取应用设置
     */
    @GetMapping("/app_settings")
    public ResponseEntity<AppSettings> getAppSettings(@RequestParam String id) {
        AppSettings appSettings = userService.getAppSettings(id);
        return ResponseEntity.ok(appSettings);
    }
}