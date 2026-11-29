package com.madesh.construction.controller;

import com.madesh.construction.model.ConstructionTask;
import com.madesh.construction.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
    private final TaskService taskService;
    public TaskController(TaskService taskService) { this.taskService = taskService; }
    @GetMapping public List<ConstructionTask> getAll() { return taskService.getAll(); }
    @GetMapping("/project/{projectId}") public List<ConstructionTask> getByProject(@PathVariable Long projectId) {
        return taskService.getByProject(projectId);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ConstructionTask create(@Valid @RequestBody ConstructionTask task, @RequestParam Long projectId) {
        return taskService.save(task, projectId);
    }
    @PutMapping("/{id}") public ConstructionTask update(@PathVariable Long id, @Valid @RequestBody ConstructionTask task,
                                                          @RequestParam Long projectId) {
        return taskService.update(id, task, projectId);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { taskService.delete(id); }
}
