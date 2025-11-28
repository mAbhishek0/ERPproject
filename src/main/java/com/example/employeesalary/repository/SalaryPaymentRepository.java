package com.example.employeesalary.repository;

import com.example.employeesalary.entity.SalaryPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for SalaryPayment entities.
 *
 * Layer: Repository  (Entity -> Repository -> Service -> Controller -> DTO)
 */
@Repository
public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {

    /**
     * Get all salary payments for a given employee, ordered by year/month descending.
     */
    List<SalaryPayment> findByEmployeeIdOrderByPayYearDescPayMonthDesc(Long employeeId);

    /**
     * Get a specific salary payment for one employee, year and month.
     */
    Optional<SalaryPayment> findByEmployeeIdAndPayYearAndPayMonth(
            Long employeeId,
            int payYear,
            int payMonth
    );
}
