package com.example.employeesalary.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO used to expose basic employee profile information
 * to the frontend without leaking sensitive fields such as
 * password hashes.
 */
public class EmployeeProfileDto {

    private Long id;
    private String employeeCode;
    private String fullName;
    private String email;
    private LocalDate joinDate;
    private boolean active;
    private BigDecimal currentMonthlySalary;

    public EmployeeProfileDto() {
    }

    public EmployeeProfileDto(Long id,
                              String employeeCode,
                              String fullName,
                              String email,
                              LocalDate joinDate,
                              boolean active,
                              BigDecimal currentMonthlySalary) {
        this.id = id;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.email = email;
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
