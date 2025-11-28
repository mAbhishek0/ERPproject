package com.example.employeesalary.repository;

import com.example.employeesalary.entity.Employee;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Employee entities.
 *
 * Layer: Repository  (Entity -> Repository -> Service -> Controller -> DTOs)
 *
 * This interface exposes only data-access concerns and is used
 * by the Service layer, not directly by controllers.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Find an employee by email (used for login).
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Case-insensitive email lookup to be robust against email casing.
     */
    @EntityGraph(attributePaths = {"department"})
    Optional<Employee> findByEmailIgnoreCase(String email);
}
