package com.example.employeesalary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO sent to the frontend with basic employee profile information.
 *
 * Layer: DTO (Entity -> Repository -> Service -> Controller -> DTO)
 *
 * Used in authentication responses and anywhere the UI needs to
 * display employee details without exposing the full entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeProfileDto {

    private Long id;
    private String employeeCode;
    private String fullName;
    private String email;
    private Long departmentId;
    private String departmentName;
    private String photographPath;
    private LocalDate joinDate;
    private boolean active;
    private BigDecimal currentMonthlySalary;
}
