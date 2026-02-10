package com.intellitask.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserProfileDTO {
    @NotBlank(message = "用户ID不能为空")
    private String id;
    
    @Size(max = 50, message = "昵称长度不能超过50")
    private String nickname;
    
    private String avatar;
    
    @Size(max = 20, message = "年级长度不能超过20")
    private String grade;

    private String school;
}
