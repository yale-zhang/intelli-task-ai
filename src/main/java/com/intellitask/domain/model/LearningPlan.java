package com.intellitask.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * 学习计划实体
 */
@Entity
@Table(name = "learning_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningPlan {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @Column(name = "source_task_id")
    private String sourceTaskId; // 关联的作业ID

    @Column(name = "source_task_title")
    private String sourceTaskTitle;

    @Column(name = "source_task_subject")
    private String sourceTaskSubject;

    private String focusArea; // 本次学习的核心突破目标

    @Column(columnDefinition = "text")
    private String deepAnalysis; // AI生成的长文本分析

    @Column(columnDefinition = "jsonb")
    private String tasks; // LearningTask[]: video, reading, exercise

    private Instant createdAt;

    // 领域行为
    public void updatePlan(String focusArea, String deepAnalysis, String tasksJson) {
        this.focusArea = focusArea;
        this.deepAnalysis = deepAnalysis;
        this.tasks = tasksJson;
    }
}
