package com.intellitask.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class HomeworkTaskDTO {
    private String id;
    
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200")
    private String title;
    
    @NotBlank(message = "科目不能为空")
    private String subject;
    
    @NotBlank(message = "类型不能为空")
    private String category;

    @NotBlank(message = "状态不能为空")
    private String status;

    private String content;

    private String deadline;

    private String source;

    private String submissionImage;
    
    private String result;
    
    @NotNull(message = "时间戳不能为空")
    private Instant timestamp;
}
