package com.intellitask.application.service.impl;

import com.intellitask.application.service.UserService;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.AppSettings;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.intellitask.infrastructure.repository.AppSettingsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private AppSettingsRepository appSettingsRepository;

    @Override
    @Transactional
    @CacheEvict(value = "user_profiles", key = "#userProfile.id")
    public UserProfile upsertUserProfile(UserProfile userProfile) {
        log.info("更新用户资料, userId: {}", userProfile.getId());
        UserProfile result = userProfileRepository.save(userProfile);
        log.info("用户资料更新成功, userId: {}", userProfile.getId());
        return result;
    }

    @Override
    @Cacheable(value = "user_profiles", key = "#userId")
    public UserProfile getUserProfile(String userId) {
        log.debug("查询用户资料, userId: {}", userId);
        return userProfileRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("用户不存在, userId: {}", userId);
                    return new BusinessException(ErrorCode.USER_NOT_FOUND);
                });
    }

    @Override
    @Transactional
    @CacheEvict(value = "app_settings", key = "#appSettings.id")
    public AppSettings updateAppSettings(AppSettings appSettings) {
        log.info("更新应用设置, userId: {}", appSettings.getId());
        AppSettings result = appSettingsRepository.save(appSettings);
        log.info("应用设置更新成功, userId: {}", appSettings.getId());
        return result;
    }

    @Override
    @Cacheable(value = "app_settings", key = "#userId")
    public AppSettings getAppSettings(String userId) {
        log.debug("查询应用设置, userId: {}", userId);
        return appSettingsRepository.findById(userId)
                .orElseGet(() -> {
                    log.warn("应用设置不存在, userId: {}", userId);
                    return AppSettings.builder().id(userId).build();
                });
    }
}
