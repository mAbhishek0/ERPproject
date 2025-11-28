package com.example.employeesalary.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Employee entities.
 *
 * Extends JpaRepository to provide standard CRUD operations and
 * declares additional query methods for login and lookups.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find an employee by email address (used for login).
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Find an employee by human-readable employee code.
     */
    Optional<Employee> findByEmployeeCode(String employeeCode);

    /**
     * Check if an employee already exists with a given email.
     * Helpful when registering employees to avoid duplicates.
     */
    boolean existsByEmail(String email);
}
