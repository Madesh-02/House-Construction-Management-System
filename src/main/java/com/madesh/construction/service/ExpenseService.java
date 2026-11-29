package com.madesh.construction.service;

import com.madesh.construction.exception.ResourceNotFoundException;
import com.madesh.construction.model.ConstructionProject;
import com.madesh.construction.model.Expense;
import com.madesh.construction.repository.ExpenseRepository;
import com.madesh.construction.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ProjectRepository projectRepository;
    public ExpenseService(ExpenseRepository expenseRepository, ProjectRepository projectRepository) {
        this.expenseRepository = expenseRepository; this.projectRepository = projectRepository;
    }
    public List<Expense> getAll() { return expenseRepository.findAll(); }
    public List<Expense> getByProject(Long projectId) { return expenseRepository.findByProjectIdOrderByExpenseDateDesc(projectId); }
    public Expense save(Expense expense, Long projectId) {
        ConstructionProject project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        expense.setProject(project);
        return expenseRepository.save(expense);
    }
    public Expense update(Long id, Expense updated, Long projectId) {
        Expense expense = expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found: " + id));
        ConstructionProject project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        expense.setExpenseTitle(updated.getExpenseTitle()); expense.setCategory(updated.getCategory());
        expense.setAmount(updated.getAmount()); expense.setExpenseDate(updated.getExpenseDate());
        expense.setPaidTo(updated.getPaidTo()); expense.setProject(project);
        return expenseRepository.save(expense);
    }
    public void delete(Long id) {
        Expense expense = expenseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found: " + id));
        expenseRepository.delete(expense);
    }
}
