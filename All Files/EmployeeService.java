package com.example.employeesalary.employee;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Service responsible for managing Employee entities.
 *
 * This layer hides repository details from the controllers and
 * applies business rules such as password hashing.
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    public Optional<Employee> findByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }

    public Optional<Employee> findByEmployeeCode(String employeeCode) {
        return employeeRepository.findByEmployeeCode(employeeCode);
    }

    public boolean existsByEmail(String email) {
        return employeeRepository.existsByEmail(email);
    }

    /**
     * Register a new employee with an encoded password.
     * In this teaching project, we keep the fields minimal.
     */
// inside EmployeeService

    @Transactional
    public Employee registerEmployee(String employeeCode,
                                     String fullName,
                                     String email,
                                     String rawPassword,
                                     LocalDate joinDate,
                                     BigDecimal currentMonthlySalary) {

        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Create the entity manually instead of using Lombok's builder()
        Employee employee = new Employee();
        employee.setEmployeeCode(employeeCode);
        employee.setFullName(fullName);
        employee.setEmail(email);
        employee.setPasswordHash(encodedPassword);
        employee.setJoinDate(joinDate);
        employee.setActive(true);
        employee.setCurrentMonthlySalary(currentMonthlySalary);

        return employeeRepository.save(employee);
    }

}
