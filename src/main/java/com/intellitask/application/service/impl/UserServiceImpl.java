package com.intellitask.application.service.impl;

import com.intellitask.application.service.UserService;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.AppSettings;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.intellitask.infrastructure.repository.AppSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private AppSettingsRepository appSettingsRepository;

    @Override
    @Transactional
    public UserProfile upsertUserProfile(UserProfile userProfile) {
        return userProfileRepository.save(userProfile);
    }

    @Override
    public UserProfile getUserProfile(String userId) {
        return userProfileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public AppSettings updateAppSettings(AppSettings appSettings) {
        return appSettingsRepository.save(appSettings);
    }

    @Override
    public AppSettings getAppSettings(String userId) {
        return appSettingsRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("App settings not found"));
    }
}