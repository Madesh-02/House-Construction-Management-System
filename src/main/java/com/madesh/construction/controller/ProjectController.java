package com.madesh.construction.controller;

import com.madesh.construction.model.ConstructionProject;
import com.madesh.construction.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {
    private final ProjectService projectService;
    public ProjectController(ProjectService projectService) { this.projectService = projectService; }
    @GetMapping public List<ConstructionProject> getAll() { return projectService.getAll(); }
    @GetMapping("/{id}") public ConstructionProject getById(@PathVariable Long id) { return projectService.getById(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ConstructionProject create(@Valid @RequestBody ConstructionProject project) { return projectService.save(project); }
    @PutMapping("/{id}") public ConstructionProject update(@PathVariable Long id, @Valid @RequestBody ConstructionProject project) {
        return projectService.update(id, project);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { projectService.delete(id); }
}
