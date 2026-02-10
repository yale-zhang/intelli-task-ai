package com.intellitask.domain.service;

import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.LearningPlan;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

/**
 * AI智能领域服务
 */
@Service
public interface AIService {
    /**
     * 从消息中提取作业内容
     * @param message 输入消息
     * @param lang 语言 (zh/en)
     * @return 提取的作业信息JSON
     */
    String extractHomeworkFromMessage(String message, String lang);

    /**
     * 从图片中提取作业内容
     * @param imageBuffer Base64编码的图片
     * @param lang 语言
     * @return 提取的作业信息JSON
     */
    String extractHomeworkFromImage(String imageBuffer, String lang);

    /**
     * 智能批改扫描
     * @param imageBuffer Base64编码的图片
     * @param prompt 提示词
     * @param lang 语言
     * @return 批改结果JSON
     */
    String gradeSubmission(String imageBuffer, String prompt, String lang);

    /**
     * 生成自适应学习路径
     * @param weaknesses 薄弱点数组
     * @param lang 语言
     * @return 学习计划JSON
     */
    String generatePlan(String[] weaknesses, String lang);

    /**
     * 生成阶段性备考建议
     * @param eventTitle 事件标题
     * @param eventType 事件类型
     * @param tasksSummary 任务总结
     * @param lang 语言
     * @return 建议文本
     */
    String generateMilestoneAdvice(String eventTitle, String eventType, String tasksSummary, String lang);

    /**
     * 分析作业并生成学习计划
     * @param homeworkTask 作业任务
     * @param lang 语言
     * @return 学习计划
     */
    LearningPlan analyzeHomeworkAndGeneratePlan(HomeworkTask homeworkTask, String lang);
}
