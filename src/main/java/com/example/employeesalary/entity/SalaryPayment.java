package com.example.employeesalary.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity representing a single salary payment for an employee.
 *
 * Layer: Entity  (Entity -> Repository -> Service -> Controller -> DTO)
 */
@Entity
@Table(name = "employee_salary")
public class SalaryPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The employee this payment belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_salary_payment_employee"))
    private Employee employee;

    /**
     * Payroll year, e.g. 2025.
     */
    @Column(name = "pay_year", nullable = false)
    private int payYear;

    /**
     * Payroll month number (1-12).
     */
    @Column(name = "pay_month", nullable = false)
    private int payMonth;

    /**
     * The date when this salary was actually paid.
     */
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "gross_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal grossAmount;

    @Column(name = "total_deductions", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalDeductions;

    @Column(name = "net_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal netAmount;

    @Column(name = "remarks", length = 255)
    private String remarks;

    // ---- Constructors ----

    public SalaryPayment() {
    }

    public SalaryPayment(Long id,
                         Employee employee,
                         int payYear,
                         int payMonth,
                         LocalDate paymentDate,
                         BigDecimal grossAmount,
                         BigDecimal totalDeductions,
                         BigDecimal netAmount,
                         String remarks) {
        this.id = id;
        this.employee = employee;
        this.payYear = payYear;
        this.payMonth = payMonth;
        this.paymentDate = paymentDate;
        this.grossAmount = grossAmount;
        this.totalDeductions = totalDeductions;
        this.netAmount = netAmount;
        this.remarks = remarks;
    }

    // ---- Getters and setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public int getPayYear() {
        return payYear;
    }

    public void setPayYear(int payYear) {
        this.payYear = payYear;
    }

    public int getPayMonth() {
        return payMonth;
    }

    public void setPayMonth(int payMonth) {
        this.payMonth = payMonth;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public void setGrossAmount(BigDecimal grossAmount) {
        this.grossAmount = grossAmount;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public void setTotalDeductions(BigDecimal totalDeductions) {
        this.totalDeductions = totalDeductions;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
