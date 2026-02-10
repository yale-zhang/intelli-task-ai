package com.intellitask.domain.service.impl;

import com.intellitask.domain.service.AsyncAIService;
import com.intellitask.domain.service.AIService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class AsyncAIServiceImpl implements AsyncAIService {

    @Autowired
    private AIService aiService;

    @Async("taskExecutor")
    @Override
    public CompletableFuture<String> extractHomeworkFromMessageAsync(String message, String lang) {
        log.info("异步提取作业信息, message: {}, lang: {}", message, lang);
        try {
            String result = aiService.extractHomeworkFromMessage(message, lang);
            log.info("异步提取作业信息完成");
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("异步提取作业信息失败", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    @Async("taskExecutor")
    @Override
    public CompletableFuture<String> gradeSubmissionAsync(String imageBuffer, String prompt, String lang) {
        log.info("异步批改作业, prompt: {}, lang: {}", prompt, lang);
        try {
            String result = aiService.gradeSubmission(imageBuffer, prompt, lang);
            log.info("异步批改作业完成");
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("异步批改作业失败", e);
            return CompletableFuture.failedFuture(e);
        }
    }

    @Async("taskExecutor")
    @Override
    public CompletableFuture<String> generatePlanAsync(String[] weaknesses, String lang) {
        log.info("异步生成学习计划, weaknesses: {}, lang: {}", String.join(", ", weaknesses), lang);
        try {
            String result = aiService.generatePlan(weaknesses, lang);
            log.info("异步生成学习计划完成");
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("异步生成学习计划失败", e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
