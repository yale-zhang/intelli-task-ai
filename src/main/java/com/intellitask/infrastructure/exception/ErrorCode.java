package com.intellitask.infrastructure.exception;

import lombok.Getter;

@Getter
public enum ErrorCode {
    SUCCESS("0000", "操作成功"),
    
    USER_NOT_FOUND("10001", "用户不存在"),
    USER_ALREADY_EXISTS("10002", "用户已存在"),
    INVALID_USER_ID("10003", "无效的用户ID"),
    UNAUTHORIZED("10004", "未授权，请先登录"),
    FORBIDDEN("10005", "无权限访问"),
    USERNAME_ALREADY_EXISTS("10006", "用户名已存在"),
    EMAIL_ALREADY_EXISTS("10007", "邮箱已存在"),
    INVALID_CREDENTIALS("10008", "用户名或密码错误"),
    INVALID_REFRESH_TOKEN("10009", "无效的刷新令牌"),
    TOKEN_EXPIRED("10010", "令牌已过期"),
    
    HOMEWORK_NOT_FOUND("20001", "作业不存在"),
    INVALID_HOMEWORK_STATUS("20002", "无效的作业状态"),
    HOMEWORK_ALREADY_SUBMITTED("20003", "作业已提交"),
    HOMEWORK_NOT_SUBMITTED("20004", "作业未提交"),
    
    LEARNING_PLAN_NOT_FOUND("30001", "学习计划不存在"),
    LEARNING_PLAN_ALREADY_EXISTS("30002", "学习计划已存在"),
    
    AI_SERVICE_ERROR("40001", "AI服务调用失败"),
    AI_RESPONSE_PARSE_ERROR("40002", "AI响应解析失败"),
    AI_TIMEOUT("40003", "AI服务超时"),
    
    VALIDATION_ERROR("50001", "参数校验失败"),
    INTERNAL_SERVER_ERROR("50000", "系统内部错误"),
    DATABASE_ERROR("50002", "数据库操作失败");
    
    private final String code;
    private final String message;
    
    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
