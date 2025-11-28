package com.example.employeesalary.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service for password hashing and verification using BCrypt.
 *
 * Used by the authentication flow to verify a user's email/password login.
 */
@Service
public class PasswordService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public boolean matches(String rawPassword, String bcryptHash) {
        return encoder.matches(rawPassword, bcryptHash);
    }

    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }
}
