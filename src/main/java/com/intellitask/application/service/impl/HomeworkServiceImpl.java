package com.intellitask.application.service.impl;

import com.intellitask.application.service.HomeworkService;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.service.AsyncAIService;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
import com.intellitask.infrastructure.repository.HomeworkTaskRepository;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
public class HomeworkServiceImpl implements HomeworkService {
    
    @Autowired
    private HomeworkTaskRepository homeworkTaskRepository;
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private AsyncAIService asyncAIService;
    
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    @CacheEvict(value = "homework_tasks", key = "#homeworkTask.id")
    public HomeworkTask upsertHomeworkTask(HomeworkTask homeworkTask) {
        log.info("更新作业任务, taskId: {}, userId: {}", homeworkTask.getId(), homeworkTask.getUser().getId());
        HomeworkTask result = homeworkTaskRepository.save(homeworkTask);
        log.info("作业任务更新成功, taskId: {}", homeworkTask.getId());
        return result;
    }

    @Override
    @Cacheable(value = "homework_tasks", key = "#userId")
    public List<HomeworkTask> getHomeworkTasksByUserId(String userId) {
        log.debug("查询用户作业列表, userId: {}", userId);
        return homeworkTaskRepository.findByUserId(userId);
    }

    @Override
    @Cacheable(value = "homework_tasks", key = "#taskId")
    public HomeworkTask getHomeworkTaskById(String taskId) {
        log.debug("查询作业任务, taskId: {}", taskId);
        return homeworkTaskRepository.findById(taskId)
                .orElseThrow(() -> {
                    log.warn("作业任务不存在, taskId: {}", taskId);
                    return new BusinessException(ErrorCode.HOMEWORK_NOT_FOUND);
                });
    }

    @Override
    @Transactional
    @CacheEvict(value = "homework_tasks", key = "#taskId")
    public HomeworkTask submitHomework(String taskId) {
        log.info("提交作业, taskId: {}", taskId);
        HomeworkTask task = getHomeworkTaskById(taskId);
        task.submit();
        HomeworkTask result = homeworkTaskRepository.save(task);
        log.info("作业提交成功, taskId: {}", taskId);
        return result;
    }

    @Override
    @Transactional
    @CacheEvict(value = "homework_tasks", key = "#taskId")
    public HomeworkTask gradeHomework(String taskId, String resultJson) {
        log.info("批改作业, taskId: {}", taskId);
        HomeworkTask task = getHomeworkTaskById(taskId);
        task.grade(resultJson);
        HomeworkTask result = homeworkTaskRepository.save(task);
        log.info("作业批改成功, taskId: {}", taskId);
        return result;
    }

    @Override
    @Transactional
    public HomeworkTask extractAndCreateHomework(String userId, String message, String lang) {
        log.info("开始提取作业信息, userId: {}, message: {}", userId, message);
        
        try {
            CompletableFuture<String> homeworkJsonFuture = asyncAIService.extractHomeworkFromMessageAsync(message, lang);
            String homeworkJson = homeworkJsonFuture.get();
            
            log.debug("AI提取结果: {}", homeworkJson);
            
            JsonNode homeworkNode = objectMapper.readTree(homeworkJson);
            
            UserProfile user = userProfileRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.warn("用户不存在, userId: {}", userId);
                        return new BusinessException(ErrorCode.USER_NOT_FOUND);
                    });
            
            HomeworkTask homeworkTask = HomeworkTask.builder()
                    .id(UUID.randomUUID().toString())
                    .user(user)
                    .title(homeworkNode.get("title").asText())
                    .subject(homeworkNode.get("subject").asText())
                    .category(homeworkNode.get("category").asText())
                    .content(homeworkNode.has("content") ? homeworkNode.get("content").asText() : null)
                    .deadline(homeworkNode.has("deadline") ? homeworkNode.get("deadline").asText() : null)
                    .status("pending")
                    .timestamp(Instant.now())
                    .build();
            
            HomeworkTask result = homeworkTaskRepository.save(homeworkTask);
            log.info("作业创建成功, taskId: {}, userId: {}", result.getId(), userId);
            return result;
        } catch (ExecutionException | InterruptedException e) {
            log.error("异步提取作业失败, userId: {}", userId, e);
            throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, "提取作业失败", e);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("提取作业失败, userId: {}", userId, e);
            throw new BusinessException(ErrorCode.AI_RESPONSE_PARSE_ERROR, "提取作业失败", e);
        }
    }
}
