package com.intellitask.application.service.impl;

import com.intellitask.application.service.HomeworkService;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.service.AIService;
import com.intellitask.infrastructure.repository.HomeworkTaskRepository;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * 作业服务实现类
 */
@Service
public class HomeworkServiceImpl implements HomeworkService {
    
    @Autowired
    private HomeworkTaskRepository homeworkTaskRepository;
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private AIService aiService;
    
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public HomeworkTask upsertHomeworkTask(HomeworkTask homeworkTask) {
        return homeworkTaskRepository.save(homeworkTask);
    }

    @Override
    public List<HomeworkTask> getHomeworkTasksByUserId(String userId) {
        return homeworkTaskRepository.findByUserId(userId);
    }

    @Override
    public HomeworkTask getHomeworkTaskById(String taskId) {
        return homeworkTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Homework task not found"));
    }

    @Override
    @Transactional
    public HomeworkTask submitHomework(String taskId) {
        HomeworkTask task = getHomeworkTaskById(taskId);
        task.submit();
        return homeworkTaskRepository.save(task);
    }

    @Override
    @Transactional
    public HomeworkTask gradeHomework(String taskId, String resultJson) {
        HomeworkTask task = getHomeworkTaskById(taskId);
        task.grade(resultJson);
        return homeworkTaskRepository.save(task);
    }

    @Override
    @Transactional
    public HomeworkTask extractAndCreateHomework(String userId, String message, String lang) {
        // 从消息中提取作业信息
        String homeworkJson = aiService.extractHomeworkFromMessage(message, lang);
        
        try {
            // 解析提取的作业信息
            JsonNode homeworkNode = objectMapper.readTree(homeworkJson);
            
            // 获取用户信息
            UserProfile user = userProfileRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // 创建作业任务
            HomeworkTask homeworkTask = HomeworkTask.builder()
                    .id(UUID.randomUUID().toString())
                    .user(user)
                    .title(homeworkNode.get("title").asText())
                    .subject(homeworkNode.get("subject").asText())
                    .category(homeworkNode.get("category").asText())
                    .status("pending")
                    .timestamp(Instant.now())
                    .build();
            
            return homeworkTaskRepository.save(homeworkTask);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract and create homework", e);
        }
    }
}