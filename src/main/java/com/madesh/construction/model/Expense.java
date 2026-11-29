package com.madesh.construction.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "expenses")
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Size(max = 120)
    private String expenseTitle;

    @NotBlank
    private String category;

    @NotNull @DecimalMin("0.01") @Column(precision = 14, scale = 2)
    private BigDecimal amount;

    @NotNull
    private LocalDate expenseDate;

    private String paidTo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "project_id", nullable = false)
    private ConstructionProject project;

    public Expense() { }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getExpenseTitle() { return expenseTitle; }
    public void setExpenseTitle(String expenseTitle) { this.expenseTitle = expenseTitle; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    public String getPaidTo() { return paidTo; }
    public void setPaidTo(String paidTo) { this.paidTo = paidTo; }
    public ConstructionProject getProject() { return project; }
    public void setProject(ConstructionProject project) { this.project = project; }
}
