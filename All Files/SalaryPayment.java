package com.example.employeesalary.salary;

import com.example.employeesalary.employee.Employee;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * SalaryPayment represents a single salary disbursement
 * for an employee for a specific month and year.
 */
@Entity
@Table(name = "salary_payments",
        indexes = {
                @Index(name = "idx_salary_employee_month",
                        columnList = "employee_id,pay_year,pay_month")
        })
public class SalaryPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Owning side of the many-to-one relation to Employee.
     * The foreign key column will be employee_id.
     */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Year of the salary payment, e.g. 2025.
     */
    @Column(name = "pay_year", nullable = false)
    private int payYear;

    /**
     * Month of the salary payment, 1-12.
     */
    @Column(name = "pay_month", nullable = false)
    private int payMonth;

    /**
     * Date on which the payment was actually made.
     */
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    /**
     * Gross salary amount before deductions.
     */
    @Column(name = "gross_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal grossAmount;

    /**
     * Total deductions for this month (tax, PF, etc.).
     */
    @Column(name = "total_deductions", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalDeductions;

    /**
     * Net amount actually paid to the employee.
     */
    @Column(name = "net_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal netAmount;

    /**
     * Optional text notes, e.g. bonus or overtime info.
     */
    @Column(name = "remarks", length = 500)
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
