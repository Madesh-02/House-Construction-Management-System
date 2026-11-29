package com.madesh.construction.repository;

import com.madesh.construction.model.ConstructionProject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<ConstructionProject, Long> { }
