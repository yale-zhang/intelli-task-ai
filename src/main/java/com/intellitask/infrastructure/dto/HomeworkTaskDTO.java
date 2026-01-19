package com.intellitask.infrastructure.dto;

import lombok.Data;

import java.time.Instant;

/**
 * 作业任务DTO
 */
@Data
public class HomeworkTaskDTO {
    private String id;
    private String userId;
    private String title;
    private String subject;
    private String category;
    private String status;
    private String result;
    private Instant timestamp;
}