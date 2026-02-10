package com.intellitask.domain.service.impl;

import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.LearningPlan;
import com.intellitask.domain.service.AIService;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.exception.ErrorCode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Media;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class AIServiceImpl implements AIService {

    @Autowired
    private ChatModel chatModel;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public String extractHomeworkFromMessage(String message, String lang) {
        log.info("AI提取作业信息, message: {}, lang: {}", message, lang);
        String template = "请从以下消息中提取作业信息，返回JSON格式：\n" +
                "消息内容：{message}\n" +
                "要求：title(简短标题), subject(科目), category(类型), deadline(截止日期), content(核心任务描述)";

        PromptTemplate promptTemplate = new PromptTemplate(template, Map.of("message", message));
        Prompt prompt = promptTemplate.create();

        var response = chatModel.call(prompt);
        String result = response.getResult().getOutput().getText();
        log.debug("AI提取结果: {}", result);
        return result;
    }

    @Override
    public String extractHomeworkFromImage(String imageBuffer, String lang) {
        log.info("AI提取作业信息(图片), lang: {}", lang);
        String template = "请从图片中提取作业信息，返回JSON格式：\n" +
                "要求：title(简短标题), subject(科目), category(类型), deadline(截止日期), content(核心任务描述)。" +
                "请使用" + ("zh".equalsIgnoreCase(lang) ? "中文" : "英文") + "回答。";

        Prompt prompt = buildVisionPrompt(template, imageBuffer);
        try {
            var response = chatModel.call(prompt);
            String result = response.getResult().getOutput().getText();
            log.debug("AI图片提取结果: {}", result);
            return result;
        } catch (Exception e) {
            log.warn("AI图片提取失败，尝试降级为文本模式", e);
            String fallback = "图片内容(base64，可能被截断)：\n" + trimBase64ForPrompt(imageBuffer) + "\n" + template;
            try {
                PromptTemplate fallbackTemplate = new PromptTemplate(fallback);
                Prompt fallbackPrompt = fallbackTemplate.create();
                var response = chatModel.call(fallbackPrompt);
                String result = response.getResult().getOutput().getText();
                log.debug("AI图片提取(降级)结果: {}", result);
                return result;
            } catch (Exception ex) {
                log.error("AI图片提取降级失败", ex);
                throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, "AI模型不支持图像输入或调用失败", ex);
            }
        }
    }

    @Override
    public String gradeSubmission(String imageBuffer, String prompt, String lang) {
        log.info("AI批改作业, prompt: {}, lang: {}", prompt, lang);
        String template = "请批改以下作业，返回JSON格式的评分结果：\n" +
                "作业内容：{prompt}\n" +
                "要求：score(得分), totalScore(总分), strengths(优点数组), weaknesses(缺点数组), " +
                "detailedFeedback(详细反馈), knowledgePoints(知识点掌握度数组[{point, mastery}])。" +
                "请使用" + ("zh".equalsIgnoreCase(lang) ? "中文" : "英文") + "回答。";

        String text = template.replace("{prompt}", prompt);
        Prompt promptObj = buildVisionPrompt(text, imageBuffer);
        try {
            var response = chatModel.call(promptObj);
            String result = response.getResult().getOutput().getText();
            log.debug("AI批改结果: {}", result);
            return result;
        } catch (Exception e) {
            log.warn("AI批改失败，尝试降级为文本模式", e);
            String fallback = text + "\n图片内容(base64，可能被截断)：\n" + trimBase64ForPrompt(imageBuffer);
            try {
                PromptTemplate fallbackTemplate = new PromptTemplate(fallback);
                Prompt fallbackPrompt = fallbackTemplate.create();
                var response = chatModel.call(fallbackPrompt);
                String result = response.getResult().getOutput().getText();
                log.debug("AI批改(降级)结果: {}", result);
                return result;
            } catch (Exception ex) {
                log.error("AI批改降级失败", ex);
                throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, "AI模型不支持图像输入或调用失败", ex);
            }
        }
    }

    @Override
    public String generatePlan(String[] weaknesses, String lang) {
        log.info("AI生成学习计划, weaknesses: {}, lang: {}", String.join(", ", weaknesses), lang);
        String template = "请根据以下薄弱点生成自适应学习计划，返回JSON格式：\n" +
                "薄弱点：{weaknesses}\n" +
                "要求：focusArea(核心突破目标), deepAnalysis(深度学情分析), " +
                "tasks(学习任务数组[{id, title, type, description, metadata}])";

        PromptTemplate promptTemplate = new PromptTemplate(template,
                Map.of("weaknesses", String.join(", ", weaknesses)));
        Prompt prompt = promptTemplate.create();

        var response = chatModel.call(prompt);
        String result = response.getResult().getOutput().getText();
        log.debug("AI学习计划结果: {}", result);
        return result;
    }

    @Override
    public String generateMilestoneAdvice(String eventTitle, String eventType, String tasksSummary, String lang) {
        log.info("AI生成备考建议, eventTitle: {}, eventType: {}, lang: {}", eventTitle, eventType, lang);
        String template = "请作为资深教师，为以下考试/节点生成简洁、可执行的备考建议：\n" +
                "事件标题：{eventTitle}\n" +
                "事件类型：{eventType}\n" +
                "近期学习与薄弱点摘要：{tasksSummary}\n" +
                "要求：输出一段精炼建议，覆盖重点复习方向、时间分配与练习策略。";

        PromptTemplate promptTemplate = new PromptTemplate(template, Map.of(
                "eventTitle", eventTitle,
                "eventType", eventType,
                "tasksSummary", tasksSummary
        ));
        Prompt prompt = promptTemplate.create();

        var response = chatModel.call(prompt);
        String result = response.getResult().getOutput().getText();
        log.debug("AI备考建议结果: {}", result);
        return result;
    }

    private Prompt buildVisionPrompt(String text, String imageBase64) {
        byte[] imageBytes = decodeBase64(imageBase64);
        MimeType mimeType = detectMimeType(imageBase64);
        UserMessage userMessage = new UserMessage(text, List.of(new Media(mimeType, imageBytes)));
        return new Prompt(List.of(userMessage));
    }

    private byte[] decodeBase64(String input) {
        try {
            String raw = input;
            int commaIndex = input.indexOf(',');
            if (commaIndex >= 0) {
                raw = input.substring(commaIndex + 1);
            }
            return Base64.getDecoder().decode(raw);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.AI_SERVICE_ERROR, "图片编码无效", e);
        }
    }

    private MimeType detectMimeType(String input) {
        if (input.startsWith("data:")) {
            int sep = input.indexOf(';');
            if (sep > 5) {
                String type = input.substring(5, sep);
                try {
                    return MimeTypeUtils.parseMimeType(type);
                } catch (Exception e) {
                    return MimeTypeUtils.IMAGE_JPEG;
                }
            }
        }
        return MimeTypeUtils.IMAGE_JPEG;
    }

    private String trimBase64ForPrompt(String input) {
        if (input == null) return "";
        String raw = input;
        int commaIndex = input.indexOf(',');
        if (commaIndex >= 0) {
            raw = input.substring(commaIndex + 1);
        }
        int maxLen = 2000;
        if (raw.length() <= maxLen) return raw;
        return raw.substring(0, maxLen) + "...(truncated)";
    }

    @Override
    public LearningPlan analyzeHomeworkAndGeneratePlan(HomeworkTask homeworkTask, String lang) {
        log.info("分析作业并生成学习计划, taskId: {}, userId: {}", homeworkTask.getId(), homeworkTask.getUser().getId());
        try {
            JsonNode resultNode = objectMapper.readTree(homeworkTask.getResult());
            JsonNode weaknessesNode = resultNode.get("weaknesses");

            String[] weaknesses = objectMapper.treeToValue(weaknessesNode, String[].class);

            String planJson = generatePlan(weaknesses, lang);
            JsonNode planNode = objectMapper.readTree(planJson);

            LearningPlan learningPlan = LearningPlan.builder()
                    .id(UUID.randomUUID().toString())
                    .user(homeworkTask.getUser())
                    .sourceTaskId(homeworkTask.getId())
                    .sourceTaskTitle(homeworkTask.getTitle())
                    .sourceTaskSubject(homeworkTask.getSubject())
                    .focusArea(planNode.get("focusArea").asText())
                    .deepAnalysis(planNode.get("deepAnalysis").asText())
                    .tasks(planNode.get("tasks").toString())
                    .createdAt(Instant.now())
                    .build();
            
            log.info("学习计划生成成功, planId: {}, taskId: {}", learningPlan.getId(), homeworkTask.getId());
            return learningPlan;
        } catch (Exception e) {
            log.error("生成学习计划失败, taskId: {}", homeworkTask.getId(), e);
            throw new BusinessException(ErrorCode.AI_RESPONSE_PARSE_ERROR, "生成学习计划失败", e);
        }
    }
}
