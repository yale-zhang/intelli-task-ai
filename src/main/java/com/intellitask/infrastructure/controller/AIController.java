package com.intellitask.infrastructure.controller;

import com.intellitask.domain.service.AIService;
import com.intellitask.infrastructure.dto.ApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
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
public class AIController {
    
    @Autowired
    private AIService aiService;

    @PostMapping("/extract-homework")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    public ResponseEntity<ApiResponse<String>> extractHomeworkFromMessage(@RequestParam @NotBlank(message = "消息不能为空") String message, 
                                                           @RequestParam(defaultValue = "zh") String lang) {
        log.info("提取作业信息请求, message: {}, lang: {}", message, lang);
        String result = aiService.extractHomeworkFromMessage(message, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/extract-homework-image")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    public ResponseEntity<ApiResponse<String>> extractHomeworkFromImage(@RequestParam @NotBlank(message = "图片内容不能为空") String imageBuffer,
                                                            @RequestParam(defaultValue = "zh") String lang) {
        log.info("提取作业信息(图片)请求, lang: {}", lang);
        String result = aiService.extractHomeworkFromImage(imageBuffer, lang);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @PostMapping("/grade-submission")
    @PreAuthorize("hasAuthority('ai:use')")
    @RateLimiter(name = "aiRateLimiter", fallbackMethod = "rateLimitFallback")
    @Retry(name = "aiRetry")
    @CircuitBreaker(name = "aiCircuitBreaker", fallbackMethod = "circuitBreakerFallback")
    public ResponseEntity<ApiResponse<String>> gradeSubmission(@RequestParam @NotBlank(message = "图片内容不能为空") String imageBuffer, 
                                                @RequestParam @NotBlank(message = "提示词不能为空") String prompt, 
                                                @RequestParam(defaultValue = "zh") String lang) {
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
