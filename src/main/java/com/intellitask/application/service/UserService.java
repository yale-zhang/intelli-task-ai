package com.intellitask.application.service;

import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.model.AppSettings;

/**
 * 用户应用服务
 */
public interface UserService {
    /**
     * 创建或更新用户资料
     * @param userProfile 用户资料
     * @return 更新后的用户资料
     */
    UserProfile upsertUserProfile(UserProfile userProfile);
    
    /**
     * 获取用户资料
     * @param userId 用户ID
     * @return 用户资料
     */
    UserProfile getUserProfile(String userId);
    
    /**
     * 更新用户应用设置
     * @param appSettings 应用设置
     * @return 更新后的应用设置
     */
    AppSettings updateAppSettings(AppSettings appSettings);
    
    /**
     * 获取用户应用设置
     * @param userId 用户ID
     * @return 应用设置
     */
    AppSettings getAppSettings(String userId);
}