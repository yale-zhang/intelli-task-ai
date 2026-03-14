package com.intellitask.infrastructure.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 统一错误响应格式
 * 
 * 所有 API 错误都返回此格式，便于前端统一处理
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "统一错误响应")
public class ErrorResponse {

    @Schema(description = "错误发生时间", example = "2026-03-14T06:00:00Z")
    private Instant timestamp;

    @Schema(description = "HTTP 状态码", example = "400")
    private int status;

    @Schema(description = "错误代码", example = "BUSINESS_ERROR")
    private String code;

    @Schema(description = "错误消息", example = "用户名或密码错误")
    private String message;

    @Schema(description = "请求路径", example = "/api/v1/auth/login")
    private String path;

    @Schema(description = "详细错误信息（仅开发环境）", example = "Validation failed: password is required")
    private String details;

    /**
     * 创建成功响应
     */
    public static ErrorResponse error(int status, String code, String message) {
        return ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status)
                .code(code)
                .message(message)
                .build();
    }

    /**
     * 创建错误响应（包含详细信息）
     */
    public static ErrorResponse error(int status, String code, String message, String path, String details) {
        return ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status)
                .code(code)
                .message(message)
                .path(path)
                .details(details)
                .build();
    }
}
