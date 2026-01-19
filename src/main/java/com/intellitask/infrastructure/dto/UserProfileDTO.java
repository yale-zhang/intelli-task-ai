package com.intellitask.infrastructure.dto;

import lombok.Data;

/**
 * 用户资料DTO
 */
@Data
public class UserProfileDTO {
    private String id;
    private String nickname;
    private String avatar;
    private String grade;
}