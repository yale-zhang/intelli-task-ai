package com.intellitask.domain.service;

import java.util.concurrent.CompletableFuture;

public interface AsyncAIService {
    
    CompletableFuture<String> extractHomeworkFromMessageAsync(String message, String lang);
    
    CompletableFuture<String> gradeSubmissionAsync(String imageBuffer, String prompt, String lang);
    
    CompletableFuture<String> generatePlanAsync(String[] weaknesses, String lang);
}
