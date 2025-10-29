package com.example.feepayment.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;

// Simple DTO to represent a fee assigned to a student (used by templates)
public class StudentFee {
    private FeeStructure feeStructure;
    private LocalDate dueDate;
    private BigDecimal amount;

    public StudentFee() {}

    public StudentFee(FeeStructure feeStructure) {
        this.feeStructure = feeStructure;
        this.dueDate = feeStructure.getDueDate();
        this.amount = feeStructure.getAmount();
    }

    public FeeStructure getFeeStructure() { return feeStructure; }
    public void setFeeStructure(FeeStructure feeStructure) { this.feeStructure = feeStructure; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
