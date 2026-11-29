package com.madesh.construction.service;

import com.madesh.construction.exception.ResourceNotFoundException;
import com.madesh.construction.model.ConstructionProject;
import com.madesh.construction.model.ConstructionTask;
import com.madesh.construction.repository.ProjectRepository;
import com.madesh.construction.repository.TaskRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository; this.projectRepository = projectRepository;
    }
    public List<ConstructionTask> getAll() { return taskRepository.findAll(); }
    public List<ConstructionTask> getByProject(Long projectId) {
        return taskRepository.findByProjectIdOrderByDueDateAsc(projectId);
    }
    public ConstructionTask save(ConstructionTask task, Long projectId) {
        ConstructionProject project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        task.setProject(project);
        return taskRepository.save(task);
    }
    public ConstructionTask update(Long id, ConstructionTask updated, Long projectId) {
        ConstructionTask task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
        ConstructionProject project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        task.setTitle(updated.getTitle()); task.setDetails(updated.getDetails());
        task.setAssignedTo(updated.getAssignedTo()); task.setPriority(updated.getPriority());
        task.setStatus(updated.getStatus()); task.setDueDate(updated.getDueDate()); task.setProject(project);
        return taskRepository.save(task);
    }
    public void delete(Long id) {
        ConstructionTask task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
        taskRepository.delete(task);
    }
}
