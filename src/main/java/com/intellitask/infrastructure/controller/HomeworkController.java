package com.intellitask.infrastructure.controller;

import com.intellitask.application.service.HomeworkService;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.infrastructure.dto.HomeworkTaskDTO;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作业控制器
 */
@RestController
@RequestMapping("/rest/v1")
public class HomeworkController {
    
    @Autowired
    private HomeworkService homeworkService;
    
    @Autowired
    private UserProfileRepository userProfileRepository;

    /**
     * 创建或更新作业任务
     */
    @PostMapping("/homework_tasks")
    public ResponseEntity<HomeworkTask> upsertHomeworkTask(@RequestBody HomeworkTaskDTO homeworkTaskDTO) {
        UserProfile user = userProfileRepository.findById(homeworkTaskDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        HomeworkTask homeworkTask = HomeworkTask.builder()
                .id(homeworkTaskDTO.getId())
                .user(user)
                .title(homeworkTaskDTO.getTitle())
                .subject(homeworkTaskDTO.getSubject())
                .category(homeworkTaskDTO.getCategory())
                .status(homeworkTaskDTO.getStatus())
                .result(homeworkTaskDTO.getResult())
                .timestamp(homeworkTaskDTO.getTimestamp())
                .build();
        
        HomeworkTask updatedTask = homeworkService.upsertHomeworkTask(homeworkTask);
        return ResponseEntity.status(201).body(updatedTask);
    }
    
    /**
     * 获取用户作业列表
     */
    @GetMapping("/homework_tasks")
    public ResponseEntity<List<HomeworkTask>> getHomeworkTasksByUserId(@RequestParam String user_id) {
        List<HomeworkTask> tasks = homeworkService.getHomeworkTasksByUserId(user_id);
        return ResponseEntity.ok(tasks);
    }
    
    /**
     * 获取作业详情
     */
    @GetMapping("/homework_tasks/{taskId}")
    public ResponseEntity<HomeworkTask> getHomeworkTaskById(@PathVariable String taskId) {
        HomeworkTask task = homeworkService.getHomeworkTaskById(taskId);
        return ResponseEntity.ok(task);
    }
    
    /**
     * 提交作业
     */
    @PostMapping("/homework_tasks/{taskId}/submit")
    public ResponseEntity<HomeworkTask> submitHomework(@PathVariable String taskId) {
        HomeworkTask updatedTask = homeworkService.submitHomework(taskId);
        return ResponseEntity.ok(updatedTask);
    }
    
    /**
     * 批改作业
     */
    @PostMapping("/homework_tasks/{taskId}/grade")
    public ResponseEntity<HomeworkTask> gradeHomework(@PathVariable String taskId, @RequestBody String resultJson) {
        HomeworkTask updatedTask = homeworkService.gradeHomework(taskId, resultJson);
        return ResponseEntity.ok(updatedTask);
    }
}