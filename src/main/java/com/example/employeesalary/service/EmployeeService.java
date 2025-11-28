package com.example.employeesalary.service;

import com.example.employeesalary.entity.Employee;
import com.example.employeesalary.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for employee-related business logic.
 *
 * Layer: Service (Entity -> Repository -> Service -> Controller -> DTOs)
 *
 * Controllers depend on this service instead of accessing the repository
 * directly, which keeps web and persistence concerns separated.
 */
@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Find an employee by id.
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    /**
     * Find an employee by email (used for login).
     */
    @Transactional(readOnly = true)
    public Optional<Employee> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String normalized = email.trim();
        return employeeRepository.findByEmailIgnoreCase(normalized);
    }

    /**
     * Persist an employee entity.
     * (Handy if you ever add registration or admin features.)
     */
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * Create a new employee from OAuth login.
     * Initializes with default values and empty salary history.
     * 
     * @param email     The email from Google OAuth
     * @param firstName First name from Google profile (optional)
     * @param lastName  Last name from Google profile (optional)
     * @return The newly created employee
     */
    public Employee createOAuthEmployee(String email, String firstName, String lastName) {
        Employee employee = new Employee();

        // Generate employee code using UUID for better uniqueness
        String employeeCode = "EMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        employee.setEmployeeCode(employeeCode);

        // Use provided name from Google or extract from email as fallback
        if (firstName != null && !firstName.isEmpty()) {
            employee.setFirstName(firstName);
        } else {
            // Fallback: extract from email (before @ symbol)
            String emailPrefix = email.substring(0, email.indexOf('@'));
            employee.setFirstName(emailPrefix);
        }

        if (lastName != null && !lastName.isEmpty()) {
            employee.setLastName(lastName);
        } else {
            employee.setLastName("");
        }

        employee.setEmail(email.toLowerCase());
        employee.setActive(true);
        employee.setJoinDate(java.time.LocalDate.now());

        // No department initially (can be assigned later by admin)
        employee.setDepartmentId(null);

        // No password hash (OAuth-only users don't need password)
        employee.setPasswordHash(null);

        // No initial salary (set to 0 to satisfy NOT NULL constraint)
        employee.setCurrentMonthlySalary(java.math.BigDecimal.ZERO);

        // Set default photograph path
        employee.setPhotographPath("profile_images/image.png");

        return employeeRepository.save(employee);
    }
}
