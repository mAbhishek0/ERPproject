package com.example.employeesalary.security;

import com.example.employeesalary.service.EmployeeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Centralized authorization policy for accessing salary data.
 *
 * Ensures that an authenticated user can only access salary information
 * for their own Employee record.
 *
 * Implementation notes:
 * - Uses the principal email from {@link SecurityContextHolder} and resolves
 *   the corresponding Employee via {@link EmployeeService#findByEmail(String)}.
 *   The lookup is case-insensitive through the service/repository layer.
 * - Returns false when unauthenticated or when the resolved employee id does
 *   not match the requested {@code employeeId}.
 */
@Component
public class SalaryAccessEvaluator {

    private final EmployeeService employeeService;

    public SalaryAccessEvaluator(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Returns true if the currently authenticated user is allowed to access
     * salary data for the given employeeId.
     */
    public boolean canAccessEmployee(Long employeeId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return false;
        }
        return employeeService.findByEmail(authentication.getName())
                .map(emp -> emp.getId().equals(employeeId))
                .orElse(false);
    }
}


