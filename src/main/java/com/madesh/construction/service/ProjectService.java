package com.madesh.construction.service;

import com.madesh.construction.exception.ResourceNotFoundException;
import com.madesh.construction.model.ConstructionProject;
import com.madesh.construction.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    public ProjectService(ProjectRepository projectRepository) { this.projectRepository = projectRepository; }

    public List<ConstructionProject> getAll() { return projectRepository.findAll(); }
    public ConstructionProject getById(Long id) {
        return projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }
    public ConstructionProject save(ConstructionProject project) { return projectRepository.save(project); }
    public ConstructionProject update(Long id, ConstructionProject updated) {
        ConstructionProject project = getById(id);
        project.setProjectName(updated.getProjectName());
        project.setLocation(updated.getLocation());
        project.setClientName(updated.getClientName());
        project.setEstimatedBudget(updated.getEstimatedBudget());
        project.setStartDate(updated.getStartDate());
        project.setExpectedEndDate(updated.getExpectedEndDate());
        project.setProgress(updated.getProgress());
        project.setStatus(updated.getStatus());
        project.setDescription(updated.getDescription());
        return projectRepository.save(project);
    }
    public void delete(Long id) { projectRepository.delete(getById(id)); }
}
