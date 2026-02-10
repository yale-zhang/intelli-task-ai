package com.intellitask.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * 作业任务实体
 */
@Entity
@Table(name = "homework_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomeworkTask {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    private String title;
    private String subject; // Math/English/...
    private String category; // Quiz/Homework/...
    private String status; // Pending -> Submitted -> Graded

    @Column(columnDefinition = "text")
    private String content;

    private String deadline;

    private String source;

    @Column(name = "submission_image", columnDefinition = "text")
    private String submissionImage;

    @Column(columnDefinition = "jsonb")
    private String result; // GradingResult: score, strengths, weaknesses

    private Instant timestamp;

    // 领域行为
    public void submit() {
        this.status = "submitted";
        this.timestamp = Instant.now();
    }

    public void grade(String resultJson) {
        this.status = "graded";
        this.result = resultJson;
        this.timestamp = Instant.now();
    }

    public void updateStatus(String status) {
        this.status = status;
    }
}
