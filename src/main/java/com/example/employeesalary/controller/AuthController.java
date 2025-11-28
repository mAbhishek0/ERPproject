package com.example.employeesalary.controller;

import com.example.employeesalary.dto.EmployeeProfileDto;
import com.example.employeesalary.dto.LoginRequestDto;
import com.example.employeesalary.dto.LoginResponseDto;
import com.example.employeesalary.entity.Employee;
import com.example.employeesalary.service.JwtService;
import com.example.employeesalary.service.EmployeeService;
import com.example.employeesalary.service.PasswordService;
import com.example.employeesalary.service.TokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Optional;

/**
 * Controller responsible for authentication endpoints.
 *
 * Layer: Controller (Entity -> Repository -> Service -> Controller -> DTO)
 *
 * Uses EmployeeService (Service layer) and JwtService (security) and exposes only
 * DTOs to the client.
 *
 * Hybrid authentication support:
 * - Email/Password issues an internal JWT (returned to the frontend) which is
 *   sent as Authorization: Bearer on subsequent requests.
 * - Google OAuth flow authenticates via an HttpOnly id_token cookie; no JWT is
 *   persisted client-side (the frontend uses a sentinel value "session").
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final EmployeeService employeeService;
    private final JwtService jwtService;
    private final PasswordService passwordService;
    private final TokenService tokenService;

    public AuthController(EmployeeService employeeService, JwtService jwtService,
            PasswordService passwordService, TokenService tokenService) {
        this.employeeService = employeeService;
        this.jwtService = jwtService;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
    }

    /**
     * Login endpoint (email/password -> internal JWT).
     *
     * Request: LoginRequestDto (email, password)
     * Response: LoginResponseDto (JWT token + EmployeeProfileDto)
     *
     * Returns 401 when user is not found or the password validation fails.
     * This endpoint is unrelated to the Google OAuth cookie-based flow.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {

        Optional<Employee> employeeOpt = employeeService.findByEmail(request.getEmail());

        if (employeeOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Employee employee = employeeOpt.get();

        // Password check delegated to PasswordService.
        if (!passwordService.matches(request.getPassword(), employee.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = jwtService.generateToken(employee.getId(), employee.getEmail());
        EmployeeProfileDto profile = toProfileDto(employee);

        LoginResponseDto response = new LoginResponseDto(token, profile);
        return ResponseEntity.ok(response);
    }

    /**
     * Get current user's profile from SecurityContext principal.
     *
     * Behavior (hybrid):
     * - For existing users (JWT or OAuth), simply returns the mapped Employee profile.
     * - For OAuth users not present in DB: if email starts with "employee" (case-insensitive),
     *   auto-provisions an Employee using given/family names from the Google id_token, else 401.
     *
     * Principal name is the email; it is set by JwtAuthenticationFilter for both
     * Authorization: Bearer JWT and id_token cookie authentication.
     */
    @GetMapping("/me")
    public ResponseEntity<EmployeeProfileDto> me(Authentication authentication, HttpServletRequest request) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = authentication.getName();
        Optional<Employee> employeeOpt = employeeService.findByEmail(email);

        // If employee doesn't exist, try to auto-register for OAuth users
        if (employeeOpt.isEmpty()) {
            // Validate email pattern (must start with "employee", case-insensitive)
            if (!isValidOAuthEmail(email)) {
                // Invalid email pattern - reject login
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // Extract name from Google ID token if available
            String firstName = null;
            String lastName = null;
            String idToken = extractIdTokenFromRequest(request);

            if (idToken != null) {
                firstName = tokenService.extractGivenNameFromIdToken(idToken);
                lastName = tokenService.extractFamilyNameFromIdToken(idToken);
            }

            // Auto-create employee for valid OAuth user with name from Google
            Employee newEmployee = employeeService.createOAuthEmployee(email, firstName, lastName);
            return ResponseEntity.ok(toProfileDto(newEmployee));
        }

        return ResponseEntity.ok(toProfileDto(employeeOpt.get()));
    }

    /**
     * Extracts ID token from request cookies.
     */
    private String extractIdTokenFromRequest(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("id_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * Validates if the email is allowed for OAuth auto-registration.
     * Email must start with "employee" (case-insensitive).
     */
    private boolean isValidOAuthEmail(String email) {
        return email != null &&
                email.toLowerCase().startsWith("employee");
    }

    // ---- Mapping helpers ----

    private EmployeeProfileDto toProfileDto(Employee employee) {
        String deptName = null;
        if (employee.getDepartment() != null) {
            deptName = employee.getDepartment().getName();
        }
        return new EmployeeProfileDto(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getDepartmentId(),
                deptName,
                employee.getPhotographPath(),
                employee.getJoinDate(),
                employee.isActive(),
                employee.getCurrentMonthlySalary());
    }
}
