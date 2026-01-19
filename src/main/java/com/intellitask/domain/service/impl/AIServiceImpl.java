package com.intellitask.domain.service.impl;

import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.service.AIService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AI智能服务实现类
 */
@Service
public class AIServiceImpl implements AIService {

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public String extractHomeworkFromMessage(String message, String lang) {
        String template = "请从以下消息中提取作业信息，返回JSON格式：\n" +
                "消息内容：{message}\n" +
                "要求：title(简短标题), subject(科目), category(类型), deadline(截止日期), content(核心任务描述)";

        PromptTemplate promptTemplate = new PromptTemplate(template, Map.of("message", message));
        Prompt prompt = promptTemplate.create();

        var response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }

    @Override
    public String gradeSubmission(String imageBuffer, String prompt, String lang) {
        String template = "请批改以下作业，返回JSON格式的评分结果：\n" +
                "作业内容：{prompt}\n" +
                "图片内容：{imageBuffer}\n" +
                "要求：score(得分), totalScore(总分), strengths(优点数组), weaknesses(缺点数组), " +
                "detailedFeedback(详细反馈), knowledgePoints(知识点掌握度数组[{point, mastery}])";

        PromptTemplate promptTemplate = new PromptTemplate(template,
                Map.of("prompt", prompt, "imageBuffer", imageBuffer));
        Prompt promptObj = promptTemplate.create();

        var response = chatModel.call(promptObj);
        return response.getResult().getOutput().getText();
    }

    @Override
    public String generatePlan(String[] weaknesses, String lang) {
        String template = "请根据以下薄弱点生成自适应学习计划，返回JSON格式：\n" +
                "薄弱点：{weaknesses}\n" +
                "要求：focusArea(核心突破目标), deepAnalysis(深度学情分析), " +
                "tasks(学习任务数组[{id, title, type, description, metadata}])";

        PromptTemplate promptTemplate = new PromptTemplate(template,
                Map.of("weaknesses", String.join(", ", weaknesses)));
        Prompt prompt = promptTemplate.create();

        var response = chatModel.call(prompt);
        return response.getResult().getOutput().getText();
    }

    @Override
    public LearningPlan analyzeHomeworkAndGeneratePlan(HomeworkTask homeworkTask, String lang) {
        try {
            // 解析作业批改结果
            JsonNode resultNode = objectMapper.readTree(homeworkTask.getResult());
            JsonNode weaknessesNode = resultNode.get("weaknesses");

            // 提取薄弱点
            String[] weaknesses = objectMapper.treeToValue(weaknessesNode, String[].class);

            // 生成学习计划
            String planJson = generatePlan(weaknesses, lang);
            JsonNode planNode = objectMapper.readTree(planJson);

            // 创建学习计划实体
            return LearningPlan.builder()
                    .id(UUID.randomUUID().toString())
                    .user(homeworkTask.getUser())
                    .sourceTaskId(homeworkTask.getId())
                    .focusArea(planNode.get("focusArea").asText())
                    .deepAnalysis(planNode.get("deepAnalysis").asText())
                    .tasks(planNode.get("tasks").toString())
                    .createdAt(Instant.now())
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("生成学习计划失败", e);
        }
    }
}
