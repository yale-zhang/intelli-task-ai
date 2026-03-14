package com.intellitask.infrastructure.exception;

import com.intellitask.infrastructure.dto.ErrorResponse;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 
 * 统一处理所有 Controller 抛出的异常，返回标准格式的错误响应
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        log.warn("业务异常：{} - {}", ex.getErrorCode().name(), ex.getMessage(), ex);
        
        ErrorCode errorCode = ex.getErrorCode();
        int status = getHttpStatusForErrorCode(errorCode);
        ErrorResponse error = ErrorResponse.error(
                status,
                errorCode.name(),
                ex.getMessage() != null ? ex.getMessage() : errorCode.getMessage(),
                request.getRequestURI(),
                isDevEnvironment() ? ex.getCause() != null ? ex.getCause().getMessage() : null : null
        );
        
        return ResponseEntity.status(status).body(error);
    }
    
    /**
     * 根据错误代码获取 HTTP 状态码
     */
    private int getHttpStatusForErrorCode(ErrorCode errorCode) {
        if (errorCode.name().contains("NOT_FOUND")) return 404;
        if (errorCode.name().contains("UNAUTHORIZED") || errorCode.name().contains("INVALID_CREDENTIALS") || errorCode.name().contains("TOKEN")) return 401;
        if (errorCode.name().contains("FORBIDDEN")) return 403;
        if (errorCode.name().contains("VALIDATION") || errorCode.name().contains("INVALID")) return 400;
        return 500;
    }

    /**
     * 参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.warn("参数验证异常：{}", ex.getMessage());
        
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDATION_ERROR",
                "请求参数验证失败",
                request.getRequestURI(),
                isDevEnvironment() ? details : null
        );
        
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * 约束违反异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {
        log.warn("约束违反异常：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                "CONSTRAINT_VIOLATION",
                ex.getMessage(),
                request.getRequestURI(),
                isDevEnvironment() ? ex.getCause() != null ? ex.getCause().getMessage() : null : null
        );
        
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * JWT Token 过期
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorResponse> handleExpiredJwtException(
            ExpiredJwtException ex, HttpServletRequest request) {
        log.warn("Token 已过期：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.UNAUTHORIZED.value(),
                "TOKEN_EXPIRED",
                "登录已过期，请重新登录",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * JWT Token 无效
     */
    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ErrorResponse> handleJwtException(
            JwtException ex, HttpServletRequest request) {
        log.warn("Token 无效：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.UNAUTHORIZED.value(),
                "TOKEN_INVALID",
                "Token 无效，请重新登录",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * 凭证错误（用户名或密码错误）
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(
            BadCredentialsException ex, HttpServletRequest request) {
        log.warn("凭证错误：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.UNAUTHORIZED.value(),
                "BAD_CREDENTIALS",
                "用户名或密码错误",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * 账户已禁用
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabledException(
            DisabledException ex, HttpServletRequest request) {
        log.warn("账户已禁用：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.FORBIDDEN.value(),
                "ACCOUNT_DISABLED",
                "账户已被禁用，请联系管理员",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * 账户已锁定
     */
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ErrorResponse> handleLockedException(
            LockedException ex, HttpServletRequest request) {
        log.warn("账户已锁定：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.FORBIDDEN.value(),
                "ACCOUNT_LOCKED",
                "账户已被锁定，请稍后再试",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * 访问被拒绝（权限不足）
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, HttpServletRequest request) {
        log.warn("访问被拒绝：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.FORBIDDEN.value(),
                "ACCESS_DENIED",
                "权限不足，无法访问该资源",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * 资源不存在
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(
            NoResourceFoundException ex, HttpServletRequest request) {
        log.warn("资源不存在：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.NOT_FOUND.value(),
                "RESOURCE_NOT_FOUND",
                "请求的资源不存在",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * 请求方法不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        log.warn("请求方法不支持：{}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                "METHOD_NOT_ALLOWED",
                "不支持该请求方法",
                request.getRequestURI(),
                null
        );
        
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(error);
    }

    /**
     * 其他未处理异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        log.error("未处理的异常：{}", ex.getMessage(), ex);
        
        ErrorResponse error = ErrorResponse.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                "服务器内部错误，请稍后再试",
                request.getRequestURI(),
                isDevEnvironment() ? ex.getMessage() : null
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * 判断是否为开发环境
     */
    private boolean isDevEnvironment() {
        String profile = System.getenv("SPRING_PROFILES_ACTIVE");
        return profile == null || "dev".equalsIgnoreCase(profile) || "local".equalsIgnoreCase(profile);
    }
}
