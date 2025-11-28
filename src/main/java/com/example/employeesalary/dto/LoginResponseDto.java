package com.example.employeesalary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO returned to the client after successful login.
 *
 * Contains the JWT token and the employee profile data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {

    private String token;
    private EmployeeProfileDto profile;
}
