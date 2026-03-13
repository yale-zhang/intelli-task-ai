package com.intellitask.application.service;

import com.intellitask.application.service.impl.HomeworkServiceImpl;
import com.intellitask.domain.model.HomeworkTask;
import com.intellitask.domain.model.User;
import com.intellitask.domain.model.UserProfile;
import com.intellitask.domain.service.AsyncAIService;
import com.intellitask.infrastructure.exception.BusinessException;
import com.intellitask.infrastructure.repository.HomeworkTaskRepository;
import com.intellitask.infrastructure.repository.UserProfileRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("HomeworkService 单元测试")
class HomeworkServiceTest {

    @Mock
    private HomeworkTaskRepository homeworkTaskRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private AsyncAIService asyncAIService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private HomeworkServiceImpl homeworkService;

    private User testUser;
    private UserProfile testProfile;
    private HomeworkTask testTask;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id("user-123")
            .username("test@example.com")
            .build();

        testProfile = UserProfile.builder()
            .id("user-123")
            .nickname("Test User")
            .build();

        testTask = HomeworkTask.builder()
            .id("task-456")
            .user(testProfile)
            .title("Math Homework")
            .subject("Mathematics")
            .category("Homework")
            .content("Solve chapter 5 problems")
            .status("pending")
            .timestamp(Instant.now())
            .build();
    }

    @Test
    @DisplayName("获取用户作业列表成功")
    void getHomeworkTasksByUserId_Success() {
        // Given
        List<HomeworkTask> tasks = Arrays.asList(testTask);
        when(homeworkTaskRepository.findByUserId("user-123")).thenReturn(tasks);

        // When
        List<HomeworkTask> result = homeworkService.getHomeworkTasksByUserId("user-123");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Math Homework", result.get(0).getTitle());
        verify(homeworkTaskRepository).findByUserId("user-123");
    }

    @Test
    @DisplayName("获取作业详情成功")
    void getHomeworkTaskById_Success() {
        // Given
        when(homeworkTaskRepository.findById("task-456")).thenReturn(Optional.of(testTask));

        // When
        HomeworkTask result = homeworkService.getHomeworkTaskById("task-456");

        // Then
        assertNotNull(result);
        assertEquals("Math Homework", result.getTitle());
        verify(homeworkTaskRepository).findById("task-456");
    }

    @Test
    @DisplayName("获取作业详情 - 作业不存在")
    void getHomeworkTaskById_NotFound() {
        // Given
        when(homeworkTaskRepository.findById("non-existent")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(BusinessException.class, () -> homeworkService.getHomeworkTaskById("non-existent"));
    }

    @Test
    @DisplayName("提交作业成功")
    void submitHomework_Success() {
        // Given
        when(homeworkTaskRepository.findById("task-456")).thenReturn(Optional.of(testTask));
        when(homeworkTaskRepository.save(any(HomeworkTask.class))).thenReturn(testTask);

        // When
        HomeworkTask result = homeworkService.submitHomework("task-456");

        // Then
        assertNotNull(result);
        assertEquals("submitted", result.getStatus());
        verify(homeworkTaskRepository).save(any(HomeworkTask.class));
    }

    @Test
    @DisplayName("创建作业成功")
    void extractAndCreateHomework_Success() throws Exception {
        // Given
        String message = "Complete math problems page 50";
        String aiResponse = "{\"title\":\"Math Homework\",\"subject\":\"Mathematics\",\"category\":\"Homework\",\"content\":\"Page 50 problems\"}";
        
        when(asyncAIService.extractHomeworkFromMessageAsync(message, "zh"))
            .thenReturn(java.util.concurrent.CompletableFuture.completedFuture(aiResponse));
        
        com.fasterxml.jackson.databind.JsonNode mockNode = new com.fasterxml.jackson.databind.node.ObjectNode(
            com.fasterxml.jackson.databind.node.JsonNodeFactory.instance)
            .put("title", "Math Homework")
            .put("subject", "Mathematics")
            .put("category", "Homework")
            .put("content", "Page 50 problems");
        when(objectMapper.readTree(aiResponse)).thenReturn(mockNode);
        
        when(userProfileRepository.findById("user-123")).thenReturn(Optional.of(testProfile));
        when(homeworkTaskRepository.save(any(HomeworkTask.class))).thenReturn(testTask);

        // When
        HomeworkTask result = homeworkService.extractAndCreateHomework("user-123", message, "zh");

        // Then
        assertNotNull(result);
        verify(homeworkTaskRepository).save(any(HomeworkTask.class));
    }
}
