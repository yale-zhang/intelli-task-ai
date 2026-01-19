package com.intellitask.infrastructure.repository;

import com.intellitask.domain.model.HomeworkTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 作业任务仓储接口
 */
@Repository
public interface HomeworkTaskRepository extends JpaRepository<HomeworkTask, String> {
    
    /**
     * 根据用户ID查询作业列表
     * @param userId 用户ID
     * @return 作业列表
     */
    List<HomeworkTask> findByUserId(String userId);
}