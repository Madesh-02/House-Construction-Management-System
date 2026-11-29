package com.madesh.construction.controller;

import com.madesh.construction.repository.ExpenseRepository;
import com.madesh.construction.repository.ProjectRepository;
import com.madesh.construction.repository.TaskRepository;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ExpenseRepository expenseRepository;
    public DashboardController(ProjectRepository projectRepository, TaskRepository taskRepository, ExpenseRepository expenseRepository) {
        this.projectRepository = projectRepository; this.taskRepository = taskRepository; this.expenseRepository = expenseRepository;
    }
    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalProjects", projectRepository.count());
        result.put("activeProjects", projectRepository.findAll().stream().filter(p -> "In Progress".equalsIgnoreCase(p.getStatus())).count());
        result.put("completedTasks", taskRepository.countByStatusIgnoreCase("Completed"));
        result.put("pendingTasks", taskRepository.countByStatusIgnoreCase("Pending") + taskRepository.countByStatusIgnoreCase("In Progress"));
        BigDecimal budget = projectRepository.findAll().stream().map(p -> p.getEstimatedBudget() == null ? BigDecimal.ZERO : p.getEstimatedBudget())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = expenseRepository.findAll().stream().map(e -> e.getAmount() == null ? BigDecimal.ZERO : e.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalBudget", budget);
        result.put("totalSpent", spent);
        result.put("remainingBudget", budget.subtract(spent));
        return result;
    }
}
