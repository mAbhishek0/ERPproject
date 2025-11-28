package com.example.employeesalary.api;

import com.example.employeesalary.api.dto.EmployeeProfileDto;
import com.example.employeesalary.api.dto.GoogleLoginRequestDto;
import com.example.employeesalary.api.dto.LoginRequestDto;
import com.example.employeesalary.api.dto.LoginResponseDto;
import com.example.employeesalary.employee.Employee;
import com.example.employeesalary.employee.EmployeeService;
import com.example.employeesalary.security.JwtService;

// Google API Client Imports
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

/**
 * Authentication controller exposing endpoints for:
 * 1. Standard Email/Password Login
 * 2. Google OAuth Login (Token Exchange)
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000") // Allow React frontend
public class AuthController {

    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Inject Google Client ID from application.properties
    @Value("${app.google.client-id}")
    private String googleClientId;

    public AuthController(EmployeeService employeeService,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Standard Login Endpoint.
     * Checks email and password hash.
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {
        return employeeService.findByEmail(request.getEmail())
                .filter(employee -> passwordMatches(request.getPassword(), employee))
                .map(this::buildLoginResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    /**
     * Google Login Endpoint.
     * Verifies Google ID Token and checks if email exists in DB.
     */
    @PostMapping("/google")
    public ResponseEntity<LoginResponseDto> googleLogin(@RequestBody GoogleLoginRequestDto request) {
        try {
            // 1. Setup the Google Verifier
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            // 2. Verify the token sent by frontend
            GoogleIdToken idToken = verifier.verify(request.getToken());
            if (idToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // 3. Extract email from the trusted token
            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();

            // 4. Account Linking / Whitelist Check
            // We look up the employee by email. If found, we issue a token.
            // If not found, we reject (Strict Whitelist).
            return employeeService.findByEmail(email)
                    .map(this::buildLoginResponse) // Generate JWT for the found employee
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> {
                        // Log this: Attempted login by non-employee: [email]
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                    });

        } catch (GeneralSecurityException | IOException e) {
            // Log the internal error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ---- Helper Methods ----

    private boolean passwordMatches(String rawPassword, Employee employee) {
        // Safety check: If user is Google-Only (passwordHash is null), standard login fails.
        if (employee.getPasswordHash() == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, employee.getPasswordHash());
    }

    private LoginResponseDto buildLoginResponse(Employee employee) {
        String token = jwtService.generateToken(employee.getId(), employee.getEmail());
        EmployeeProfileDto profileDto = toProfileDto(employee);
        return new LoginResponseDto(token, profileDto);
    }

    private EmployeeProfileDto toProfileDto(Employee employee) {
        return new EmployeeProfileDto(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getJoinDate(),
                employee.isActive(),
                employee.getCurrentMonthlySalary()
        );
    }
}