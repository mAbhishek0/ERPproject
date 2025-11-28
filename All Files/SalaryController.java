package com.example.employeesalary.api;

import com.example.employeesalary.api.dto.SalaryPaymentDto;
import com.example.employeesalary.employee.Employee;
import com.example.employeesalary.employee.EmployeeService;
import com.example.employeesalary.salary.PdfService;
import com.example.employeesalary.salary.SalaryHistoryService;
import com.example.employeesalary.salary.SalaryPayment;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST controller exposing endpoints for viewing salary history,
 * specific monthly salary, and downloading salary slip PDFs.
 */
@RestController
@RequestMapping("/api/employees")
@Validated
public class SalaryController {

    private final SalaryHistoryService salaryHistoryService;
    private final EmployeeService employeeService;
    private final PdfService pdfService;
    private static final Logger log = LoggerFactory.getLogger(SalaryController.class);

    public SalaryController(SalaryHistoryService salaryHistoryService,
                            EmployeeService employeeService,
                            PdfService pdfService) {
        this.salaryHistoryService = salaryHistoryService;
        this.employeeService = employeeService;
        this.pdfService = pdfService;
    }


    /**
     * Get the salary history for a given employee.
     * Example: GET /api/employees/1/salary-history
     */
    @GetMapping("/{employeeId}/salary-history")
    public ResponseEntity<List<SalaryPaymentDto>> getSalaryHistory(
            @PathVariable("employeeId") Long employeeId) {

        if (!isCurrentEmployee(employeeId)) {
            return ResponseEntity.status(403).build();
        }

        Optional<Employee> employeeOpt = employeeService.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<SalaryPayment> payments =
                salaryHistoryService.getSalaryHistoryForEmployee(employeeId);

        List<SalaryPaymentDto> dtoList = payments.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtoList);
    }

    /**
     * Download salary slip as PDF for a specific month.
     * Example: GET /api/employees/1/salary/2025/3/slip
     */
    @GetMapping("/{employeeId}/salary/{year}/{month}/slip")
    public ResponseEntity<byte[]> downloadSalarySlip(
            @PathVariable Long employeeId,
            @PathVariable @Min(2000) @Max(2100) int year,
            @PathVariable @Min(1) @Max(12) int month) {

        if (!isCurrentEmployee(employeeId)) {
            return ResponseEntity.status(403).build();
        }

        Optional<Employee> employeeOpt = employeeService.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Optional<SalaryPayment> paymentOpt =
                salaryHistoryService.getSalaryForMonth(employeeId, year, month);
        if (paymentOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Employee employee = employeeOpt.get();
        SalaryPayment payment = paymentOpt.get();

        byte[] pdfBytes = pdfService.generateSalarySlip(employee, payment);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("salary-slip-" + year + "-" + month + ".pdf")
                        .build());

        log.info("Salary slip downloaded | employeeId={} year={} month={}", employeeId, year, month);
        return ResponseEntity
                .ok()
                .headers(headers)
                .body(pdfBytes);
    }

    /**
     * Get a specific salary payment for a given year and month.
     * Example: GET /api/employees/1/salary/2025/3
     */
    @GetMapping("/{employeeId}/salary/{year}/{month}")
    public ResponseEntity<SalaryPaymentDto> getSalaryForMonth(
            @PathVariable("employeeId") Long employeeId,
            @PathVariable("year") @Min(2000) @Max(2100) int year,
            @PathVariable("month") @Min(1) @Max(12) int month) {

        if (!isCurrentEmployee(employeeId)) {
            return ResponseEntity.status(403).build();
        }

        Optional<SalaryPayment> paymentOpt =
                salaryHistoryService.getSalaryForMonth(employeeId, year, month);

        return paymentOpt
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private SalaryPaymentDto toDto(SalaryPayment payment) {
        return new SalaryPaymentDto(
                payment.getId(),
                payment.getPayYear(),
                payment.getPayMonth(),
                payment.getPaymentDate(),
                payment.getGrossAmount(),
                payment.getTotalDeductions(),
                payment.getNetAmount(),
                payment.getRemarks()
        );
    }

    private boolean isCurrentEmployee(Long employeeId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        Object principal = auth.getPrincipal();
        Long currentId = null;
        // Accept either lean principal or fallback entity if present
        if (principal instanceof com.example.employeesalary.security.AuthenticatedEmployee ae) {
            currentId = ae.id();
        } else if (principal instanceof Employee e) {
            currentId = e.getId();
        }
        return currentId != null && currentId.equals(employeeId);
    }
}
