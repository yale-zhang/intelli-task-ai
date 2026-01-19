package com.intellitask.infrastructure.controller;

import com.intellitask.domain.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AI智能服务控制器
 */
@RestController
@RequestMapping("/api/ai")
public class AIController {
    
    @Autowired
    private AIService aiService;

    /**
     * 从消息中提取作业内容
     */
    @PostMapping("/extract-homework")
    public ResponseEntity<String> extractHomeworkFromMessage(@RequestParam String message, 
                                                           @RequestParam(defaultValue = "zh") String lang) {
        String result = aiService.extractHomeworkFromMessage(message, lang);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 智能批改扫描
     */
    @PostMapping("/grade-submission")
    public ResponseEntity<String> gradeSubmission(@RequestParam String imageBuffer, 
                                                @RequestParam String prompt, 
                                                @RequestParam(defaultValue = "zh") String lang) {
        String result = aiService.gradeSubmission(imageBuffer, prompt, lang);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 生成自适应学习路径
     */
    @PostMapping("/generate-plan")
    public ResponseEntity<String> generatePlan(@RequestParam String[] weaknesses, 
                                             @RequestParam(defaultValue = "zh") String lang) {
        String result = aiService.generatePlan(weaknesses, lang);
        return ResponseEntity.ok(result);
    }
}