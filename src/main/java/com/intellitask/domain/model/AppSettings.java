package com.intellitask.domain.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * 应用设置实体
 */
@Entity
@Table(name = "app_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppSettings {
    @Id
    private String id; // User ID

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id", referencedColumnName = "id")
    private UserProfile user;

    private String aiProvider; // gemini/deepseek
    private String geminiApiKey;
    private String supabaseUrl;
    private String supabaseKey;

    @Column(columnDefinition = "jsonb")
    private String settings;

    // 领域行为
    public void updateAiProvider(String aiProvider) {
        this.aiProvider = aiProvider;
    }

    public void updateApiKeys(String geminiApiKey, String supabaseUrl, String supabaseKey) {
        this.geminiApiKey = geminiApiKey;
        this.supabaseUrl = supabaseUrl;
        this.supabaseKey = supabaseKey;
    }
}
