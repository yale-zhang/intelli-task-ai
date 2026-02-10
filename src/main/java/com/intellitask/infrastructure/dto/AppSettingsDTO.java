package com.intellitask.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AppSettingsDTO {
    @NotBlank(message = "设置ID不能为空")
    private String id;
    
    private String aiProvider;
    private String geminiApiKey;
    private String supabaseUrl;
    private String supabaseKey;

    private String settings;
}
