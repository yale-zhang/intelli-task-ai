package com.intellitask.infrastructure.dto;

import lombok.Data;

import java.time.Instant;

/**
 * 学习计划DTO
 */
@Data
public class LearningPlanDTO {
    private String id;
    private String userId;
    private String sourceTaskId;
    private String focusArea;
    private String deepAnalysis;
    private String tasks;
    private Instant createdAt;
}