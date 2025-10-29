package com.example.feepayment.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fee_structures")
public class FeeStructure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "fee_category_id")
    private FeeCategory feeCategory;

    @NotNull
    @Column(nullable = false)
    private BigDecimal amount;

    private LocalDate dueDate;

    private String academicSession; // e.g. "2025-2026"

    private String notes;

    // constructors, getters, setters
    public FeeStructure() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public FeeCategory getFeeCategory() { return feeCategory; }
    public void setFeeCategory(FeeCategory feeCategory) { this.feeCategory = feeCategory; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public String getAcademicSession() { return academicSession; }
    public void setAcademicSession(String academicSession) { this.academicSession = academicSession; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
