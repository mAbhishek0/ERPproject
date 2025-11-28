package com.example.employeesalary.employee;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Employee entity representing a single employee in the system.
 *
 * This entity will be linked to SalaryPayment records to show
 * salary history and generate salary slips for individual months.
 */
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * A human-readable employee code (e.g. EMP001).
     * Unique but separate from the technical primary key.
     */
    @Column(name = "employee_code", nullable = false, unique = true, length = 30)
    private String employeeCode;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Store a password hash (e.g. BCrypt), never a plain-text password.
     * Actual hashing will be done in the service layer.
     */
    @Column(name = "password_hash", length = 200)
    private String passwordHash;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    /**
     * Current agreed monthly salary for display on the UI.
     * Individual salary payments will be stored in SalaryPayment.
     */
    @Column(name = "current_monthly_salary", precision = 12, scale = 2, nullable = false)
    private BigDecimal currentMonthlySalary;

    // ---- Constructors ----

    public Employee() {
    }

    public Employee(Long id,
                    String employeeCode,
                    String fullName,
                    String email,
                    String passwordHash,
                    LocalDate joinDate,
                    boolean active,
                    BigDecimal currentMonthlySalary) {
        this.id = id;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.joinDate = joinDate;
        this.active = active;
        this.currentMonthlySalary = currentMonthlySalary;
    }

    // ---- Getters and setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public BigDecimal getCurrentMonthlySalary() {
        return currentMonthlySalary;
    }

    public void setCurrentMonthlySalary(BigDecimal currentMonthlySalary) {
        this.currentMonthlySalary = currentMonthlySalary;
    }
}
