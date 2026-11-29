package com.madesh.construction.repository;

import com.madesh.construction.model.ProjectDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<ProjectDocument, Long> {
    List<ProjectDocument> findByProjectIdOrderByUploadedAtDesc(Long projectId);
}
