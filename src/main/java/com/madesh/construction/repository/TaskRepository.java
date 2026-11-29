package com.madesh.construction.repository;

import com.madesh.construction.model.ConstructionTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<ConstructionTask, Long> {
    List<ConstructionTask> findByProjectIdOrderByDueDateAsc(Long projectId);
    long countByStatusIgnoreCase(String status);
}
