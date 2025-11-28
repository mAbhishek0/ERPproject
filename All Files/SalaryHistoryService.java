package com.example.employeesalary.salary;

import com.example.employeesalary.employee.Employee;
import com.example.employeesalary.employee.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service responsible for reading salary history information.
 *
 * Controllers will use this service to load data for the
 * "View Salary History" screen and for a particular month's slip.
 */
@Service
public class SalaryHistoryService {

    private final SalaryPaymentRepository salaryPaymentRepository;
    private final EmployeeService employeeService;

    public SalaryHistoryService(SalaryPaymentRepository salaryPaymentRepository,
                                EmployeeService employeeService) {
        this.salaryPaymentRepository = salaryPaymentRepository;
        this.employeeService = employeeService;
    }

    /**
     * Get the salary history for a given employee id.
     *
     * Returns an empty list if the employee does not exist or
     * has no salary payments yet.
     */
    @Transactional(readOnly = true)
    public List<SalaryPayment> getSalaryHistoryForEmployee(Long employeeId) {
        Optional<Employee> employeeOpt = employeeService.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            return Collections.emptyList();
        }
        Employee employee = employeeOpt.get();
        return salaryPaymentRepository.findByEmployeeOrderByPaymentDateDesc(employee);
    }

    /**
     * Get a specific salary payment for a given employee id,
     * year and month (1-12). This will later be used to render
     * or download the salary slip for that month.
     */
    @Transactional(readOnly = true)
    public Optional<SalaryPayment> getSalaryForMonth(Long employeeId,
                                                     int year,
                                                     int month) {
        Optional<Employee> employeeOpt = employeeService.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            return Optional.empty();
        }
        Employee employee = employeeOpt.get();
        return salaryPaymentRepository.findByEmployeeAndPayYearAndPayMonth(
                employee,
                year,
                month
        );
    }
}
