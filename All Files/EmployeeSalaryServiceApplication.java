package com.example.employeesalary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Employee Salary History Service.
 *
 * This class is intentionally simple and uses only the non-deprecated
 * Spring Boot 3 APIs. All configuration (security, JPA, etc.) will be
 * placed in separate @Configuration classes under subpackages.
 */
@SpringBootApplication
public class EmployeeSalaryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeSalaryServiceApplication.class, args);
    }
}
