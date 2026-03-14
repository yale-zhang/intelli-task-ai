package com.intellitask.infrastructure.controller;

import com.intellitask.domain.service.AIService;
import com.intellitask.infrastructure.dto.ApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/ai")
@Validated
@Tag(name = "AI 功能", description = "AI 图像识别、作业提取、智能批改接口")
public class AIController {
    
    @Autowired
    private AIService aiService;

    @PostMapping("/extract-homework")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    @Operation(summary = "从文本提取作业", description = "从消息文本中提取作业信息 (题目、科目、难度等)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "提取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "消息为空"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "请求频率超限"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "服务暂时不可用")
    })
    public ResponseEntity<ApiResponse<String>> extractHomeworkFromMessage(
            @Parameter(description = "消息文本", required = true) @RequestParam @NotBlank(message = "消息不能为空") String message,
            @Parameter(description = "语言 (zh/en)", required = false) @RequestParam(defaultValue = "zh") String lang) {
        log.info("提取作业信息请求, message: {}, lang: {}", message, lang);
        String result = aiService.extractHomeworkFromMessage(message, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/extract-homework-image")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    @Operation(summary = "从图片提取作业", description = "从作业图片中提取题目信息 (支持数学公式、图表等)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "提取成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "图片内容无效"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "请求频率超限"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "服务暂时不可用")
    })
    public ResponseEntity<ApiResponse<String>> extractHomeworkFromImage(
            @Parameter(description = "图片 Base64 编码", required = true) @RequestParam @NotBlank(message = "图片内容不能为空") String imageBuffer,
            @Parameter(description = "语言 (zh/en)", required = false) @RequestParam(defaultValue = "zh") String lang) {
        log.info("提取作业信息(图片)请求, lang: {}", lang);
        String result = aiService.extractHomeworkFromImage(imageBuffer, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @PostMapping("/grade-submission")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    @Operation(summary = "AI 智能批改", description = "使用 AI 批改作业并返回评分和反馈")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "批改成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "请求参数无效"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "请求频率超限"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "503", description = "服务暂时不可用")
    })
    public ResponseEntity<ApiResponse<String>> gradeSubmission(
            @Parameter(description = "学生作业图片 Base64", required = true) @RequestParam @NotBlank(message = "图片内容不能为空") String imageBuffer,
            @Parameter(description = "批改提示词", required = true) @RequestParam @NotBlank(message = "提示词不能为空") String prompt,
            @Parameter(description = "语言 (zh/en)", required = false) @RequestParam(defaultValue = "zh") String lang) {
        log.info("批改作业请求, prompt: {}, lang: {}", prompt, lang);
        String result = aiService.gradeSubmission(imageBuffer, prompt, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @PostMapping("/generate-plan")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    public ResponseEntity<ApiResponse<String>> generatePlan(@RequestParam String[] weaknesses, 
                                             @RequestParam(defaultValue = "zh") String lang) {
        log.info("生成学习计划请求, weaknesses: {}, lang: {}", String.join(", ", weaknesses), lang);
        String result = aiService.generatePlan(weaknesses, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/milestone-advice")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    public ResponseEntity<ApiResponse<String>> generateMilestoneAdvice(@RequestParam @NotBlank(message = "事件标题不能为空") String eventTitle,
                                                         @RequestParam @NotBlank(message = "事件类型不能为空") String eventType,
                                                         @RequestParam String tasksSummary,
                                                         @RequestParam(defaultValue = "zh") String lang) {
        log.info("生成备考建议请求, eventTitle: {}, eventType: {}, lang: {}", eventTitle, eventType, lang);
        String result = aiService.generateMilestoneAdvice(eventTitle, eventType, tasksSummary, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    public ResponseEntity<ApiResponse<String>> rateLimitFallback(Exception e) {
        log.warn("触发限流, {}", e.getMessage());
        return ResponseEntity.status(429).body(ApiResponse.error(429, "请求过于频繁，请稍后再试"));
    }
    
    public ResponseEntity<ApiResponse<String>> circuitBreakerFallback(Exception e) {
        log.warn("触发熔断, {}", e.getMessage());
        return ResponseEntity.status(503).body(ApiResponse.error(503, "AI服务暂时不可用，请稍后再试"));
    }
}
