package com.example.employeesalary.salary;

import com.example.employeesalary.employee.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for SalaryPayment entities.
 *
 * Provides methods to retrieve salary history for an employee
 * and a specific month's salary record.
 */
@Repository
public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {

    /**
     * Get all salary payments for a given employee, ordered by payment date
     * from newest to oldest. Used for the "View Salary History" screen.
     */
    List<SalaryPayment> findByEmployeeOrderByPaymentDateDesc(Employee employee);

    /**
     * Get a specific salary payment for an employee for a given year and month.
     * Used when the user wants to open/download a salary slip for that month.
     */
    Optional<SalaryPayment> findByEmployeeAndPayYearAndPayMonth(Employee employee,
                                                                int payYear,
                                                                int payMonth);
}
