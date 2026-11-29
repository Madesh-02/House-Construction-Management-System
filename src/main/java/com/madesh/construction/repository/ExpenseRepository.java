package com.madesh.construction.repository;

import com.madesh.construction.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.math.BigDecimal;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByProjectIdOrderByExpenseDateDesc(Long projectId);
    List<Expense> findTop8ByOrderByExpenseDateDesc();
}
