package com.example.employeesalary.controller;

import com.example.employeesalary.dto.SalaryPaymentDto;
import com.example.employeesalary.entity.Employee;
import com.example.employeesalary.entity.SalaryPayment;
import com.example.employeesalary.service.EmployeeService;
import com.example.employeesalary.service.PdfService;
import com.example.employeesalary.service.SalaryHistoryService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller exposing endpoints for viewing salary history,
 * specific monthly salary, and downloading salary slip PDFs.
 *
 * Layer: Controller  (Entity -> Repository -> Service -> Controller -> DTO)
 *
 * Security:
 * - All endpoints are protected with {@code @PreAuthorize(@salaryAccessEvaluator.canAccessEmployee(#employeeId))}
 *   which ensures an authenticated user can only access their own data. See
 *   {@link com.example.employeesalary.security.SalaryAccessEvaluator}.
 */
@RestController
@RequestMapping("/api/employees")
public class SalaryController {

    private final SalaryHistoryService salaryHistoryService;
    private final EmployeeService employeeService;
    private final PdfService pdfService;

    public SalaryController(SalaryHistoryService salaryHistoryService,
                            EmployeeService employeeService,
                            PdfService pdfService) {
        this.salaryHistoryService = salaryHistoryService;
        this.employeeService = employeeService;
        this.pdfService = pdfService;
    }

    /**
     * Get the salary history for a given employee.
     *
     * Example: GET /api/employees/{employeeId}/salary-history
     * Returns an empty list if the employee has no salary records yet.
     */
    @GetMapping("/{employeeId}/salary-history")
    @PreAuthorize("@salaryAccessEvaluator.canAccessEmployee(#employeeId)")
    public ResponseEntity<List<SalaryPaymentDto>> getSalaryHistory(
            @PathVariable("employeeId") Long employeeId) {

        List<SalaryPayment> payments =
                salaryHistoryService.getSalaryHistoryForEmployee(employeeId);

        List<SalaryPaymentDto> dtoList = payments.stream()
                .map(this::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtoList);
    }

    /**
     * Get a specific salary payment for a given year and month.
     *
     * Example: GET /api/employees/{employeeId}/salary/{year}/{month}
     * Returns 404 if the requested record is not found.
     */
    @GetMapping("/{employeeId}/salary/{year}/{month}")
    @PreAuthorize("@salaryAccessEvaluator.canAccessEmployee(#employeeId)")
    public ResponseEntity<SalaryPaymentDto> getSalaryForMonth(
            @PathVariable("employeeId") Long employeeId,
            @PathVariable("year") int year,
            @PathVariable("month") int month) {

        Optional<SalaryPayment> paymentOpt =
                salaryHistoryService.getSalaryForMonth(employeeId, year, month);

        return paymentOpt
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Download salary slip as PDF for a specific month.
     *
     * Example: GET /api/employees/{employeeId}/salary/{year}/{month}/slip
     * Response headers:
     * - {@code Content-Type: application/pdf}
     * - {@code Content-Disposition: attachment; filename="salary-slip-<year>-<month>.pdf"}
     * Returns 404 if either the employee or the monthly payment is not found.
     */
    @GetMapping("/{employeeId}/salary/{year}/{month}/slip")
    @PreAuthorize("@salaryAccessEvaluator.canAccessEmployee(#employeeId)")
    public ResponseEntity<byte[]> downloadSalarySlip(
            @PathVariable Long employeeId,
            @PathVariable int year,
            @PathVariable int month) {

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

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(pdfBytes);
    }

    // ---- Helper to convert entity to DTO ----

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
}
