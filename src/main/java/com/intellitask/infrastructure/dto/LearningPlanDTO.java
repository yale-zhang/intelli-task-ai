package com.intellitask.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class LearningPlanDTO {
    private String id;
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    
    @NotBlank(message = "源任务ID不能为空")
    private String sourceTaskId;

    private String sourceTaskTitle;

    private String sourceTaskSubject;
    
    @NotBlank(message = "重点领域不能为空")
    @Size(max = 200, message = "重点领域长度不能超过200")
    private String focusArea;
    
    private String deepAnalysis;
    
    private String tasks;
    
    @NotNull(message = "创建时间不能为空")
    private Instant createdAt;
}
