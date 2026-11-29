package com.madesh.construction.controller;

import com.madesh.construction.model.Expense;
import com.madesh.construction.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {
    private final ExpenseService expenseService;
    public ExpenseController(ExpenseService expenseService) { this.expenseService = expenseService; }
    @GetMapping public List<Expense> getAll() { return expenseService.getAll(); }
    @GetMapping("/project/{projectId}") public List<Expense> getByProject(@PathVariable Long projectId) {
        return expenseService.getByProject(projectId);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Expense create(@Valid @RequestBody Expense expense, @RequestParam Long projectId) {
        return expenseService.save(expense, projectId);
    }
    @PutMapping("/{id}") public Expense update(@PathVariable Long id, @Valid @RequestBody Expense expense,
                                                 @RequestParam Long projectId) {
        return expenseService.update(id, expense, projectId);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { expenseService.delete(id); }
}
