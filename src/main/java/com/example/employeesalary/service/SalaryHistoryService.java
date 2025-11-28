package com.example.employeesalary.service;

import com.example.employeesalary.entity.SalaryPayment;
import com.example.employeesalary.repository.SalaryPaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service for salary history and monthly salary lookups.
 *
 * Layer: Service  (Entity -> Repository -> Service -> Controller -> DTO)
 *
 * Notes:
 * - The history method returns an empty list when no records exist (new users).
 * - The monthly lookup uses {@link Optional} and will be empty when no record
 *   is found for the specified (employeeId, year, month) combination.
 */
@Service
public class SalaryHistoryService {

    private final SalaryPaymentRepository salaryPaymentRepository;

    public SalaryHistoryService(SalaryPaymentRepository salaryPaymentRepository) {
        this.salaryPaymentRepository = salaryPaymentRepository;
    }

    /**
     * Get the full salary history for an employee.
     * Returns an empty list when the employee has no records.
     */
    public List<SalaryPayment> getSalaryHistoryForEmployee(Long employeeId) {
        return salaryPaymentRepository
                .findByEmployeeIdOrderByPayYearDescPayMonthDesc(employeeId);
    }

    /**
     * Get a specific month's salary payment for an employee.
     * Returns {@link Optional#empty()} if no record exists for the (year, month).
     */
    public Optional<SalaryPayment> getSalaryForMonth(Long employeeId, int year, int month) {
        return salaryPaymentRepository
                .findByEmployeeIdAndPayYearAndPayMonth(employeeId, year, month);
    }
}
