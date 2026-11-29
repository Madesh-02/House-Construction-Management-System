package com.madesh.construction.service;

import com.madesh.construction.model.ConstructionProject;
import com.madesh.construction.model.ConstructionTask;
import com.madesh.construction.model.Expense;
import com.madesh.construction.repository.ExpenseRepository;
import com.madesh.construction.repository.ProjectRepository;
import com.madesh.construction.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class SampleDataLoader implements CommandLineRunner {
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ExpenseRepository expenseRepository;
    public SampleDataLoader(ProjectRepository projectRepository, TaskRepository taskRepository, ExpenseRepository expenseRepository) {
        this.projectRepository = projectRepository; this.taskRepository = taskRepository; this.expenseRepository = expenseRepository;
    }
    @Override
    public void run(String... args) {
        if (projectRepository.count() > 0) return;
        ConstructionProject first = new ConstructionProject();
        first.setProjectName("Modern Villa Construction"); first.setLocation("Chennai, Tamil Nadu");
        first.setClientName("Arun Kumar"); first.setEstimatedBudget(new BigDecimal("4500000"));
        first.setStartDate(LocalDate.now().minusDays(45)); first.setExpectedEndDate(LocalDate.now().plusDays(120));
        first.setProgress(42); first.setStatus("In Progress"); first.setDescription("Two-floor residential villa construction.");
        projectRepository.save(first);

        ConstructionProject second = new ConstructionProject();
        second.setProjectName("Independent House Renovation"); second.setLocation("Coimbatore, Tamil Nadu");
        second.setClientName("Priya S"); second.setEstimatedBudget(new BigDecimal("1800000"));
        second.setStartDate(LocalDate.now().minusDays(20)); second.setExpectedEndDate(LocalDate.now().plusDays(75));
        second.setProgress(25); second.setStatus("In Progress"); second.setDescription("Renovation and interior improvement work.");
        projectRepository.save(second);

        ConstructionProject third = new ConstructionProject();
        third.setProjectName("Compact Family Home"); third.setLocation("Madurai, Tamil Nadu");
        third.setClientName("Karthik R"); third.setEstimatedBudget(new BigDecimal("2600000"));
        third.setStartDate(LocalDate.now().minusDays(100)); third.setExpectedEndDate(LocalDate.now().minusDays(5));
        third.setProgress(100); third.setStatus("Completed"); third.setDescription("Single-floor family home.");
        projectRepository.save(third);

        addTask(first, "Complete ground floor brickwork", "Finish remaining wall sections.", "Ramesh", "High", "In Progress", LocalDate.now().plusDays(5));
        addTask(first, "Electrical wiring", "First floor wiring and switch boxes.", "Suresh", "Medium", "Pending", LocalDate.now().plusDays(12));
        addTask(second, "Order bathroom fittings", "Confirm material list with the client.", "Vijay", "Low", "Completed", LocalDate.now().minusDays(2));
        addExpense(first, "Cement purchase", "Materials", "68500", LocalDate.now().minusDays(8), "Sri Lakshmi Traders");
        addExpense(first, "Site labour payment", "Labour", "42000", LocalDate.now().minusDays(3), "Labour team");
        addExpense(second, "Plumbing materials", "Materials", "18500", LocalDate.now().minusDays(1), "City Hardware");
    }
    private void addTask(ConstructionProject project, String title, String details, String person, String priority, String status, LocalDate due) {
        ConstructionTask task = new ConstructionTask(); task.setProject(project); task.setTitle(title); task.setDetails(details);
        task.setAssignedTo(person); task.setPriority(priority); task.setStatus(status); task.setDueDate(due); taskRepository.save(task);
    }
    private void addExpense(ConstructionProject project, String title, String category, String amount, LocalDate date, String paidTo) {
        Expense expense = new Expense(); expense.setProject(project); expense.setExpenseTitle(title); expense.setCategory(category);
        expense.setAmount(new BigDecimal(amount)); expense.setExpenseDate(date); expense.setPaidTo(paidTo); expenseRepository.save(expense);
    }
}
