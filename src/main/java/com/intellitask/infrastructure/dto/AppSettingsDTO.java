package com.intellitask.infrastructure.dto;

import lombok.Data;

/**
 * 应用设置DTO
 */
@Data
public class AppSettingsDTO {
    private String id;
    private String aiProvider;
    private String geminiApiKey;
    private String supabaseUrl;
    private String supabaseKey;
}