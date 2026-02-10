package com.intellitask.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * 用户资料聚合根
 */
@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {
    @Id
    private String id; // WeChat/GitHub ID

    private String nickname;
    private String avatar;
    private String grade;
    private String school;

    // 关系映射
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HomeworkTask> homeworkTasks;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LearningPlan> learningPlans;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private AppSettings appSettings;

    // 领域行为
    public void updateProfile(String nickname, String avatar, String grade) {
        this.nickname = nickname;
        this.avatar = avatar;
        this.grade = grade;
    }
}
