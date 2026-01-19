package com.intellitask.application.service;

import com.intellitask.domain.model.HomeworkTask;
import java.util.List;

/**
 * 作业应用服务
 */
public interface HomeworkService {
    /**
     * 创建或更新作业
     * @param homeworkTask 作业任务
     * @return 更新后的作业任务
     */
    HomeworkTask upsertHomeworkTask(HomeworkTask homeworkTask);
    
    /**
     * 获取用户作业列表
     * @param userId 用户ID
     * @return 作业列表
     */
    List<HomeworkTask> getHomeworkTasksByUserId(String userId);
    
    /**
     * 获取作业详情
     * @param taskId 作业ID
     * @return 作业详情
     */
    HomeworkTask getHomeworkTaskById(String taskId);
    
    /**
     * 提交作业
     * @param taskId 作业ID
     * @return 更新后的作业任务
     */
    HomeworkTask submitHomework(String taskId);
    
    /**
     * 批改作业
     * @param taskId 作业ID
     * @param resultJson 批改结果JSON
     * @return 更新后的作业任务
     */
    HomeworkTask gradeHomework(String taskId, String resultJson);
    
    /**
     * 从消息中提取作业并创建任务
     * @param userId 用户ID
     * @param message 消息内容
     * @param lang 语言
     * @return 创建的作业任务
     */
    HomeworkTask extractAndCreateHomework(String userId, String message, String lang);
}