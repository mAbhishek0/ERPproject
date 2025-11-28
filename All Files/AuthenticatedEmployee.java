package com.example.employeesalary.security;

import java.io.Serializable;

/**
 * Minimal authenticated principal used in SecurityContext.
 * Holds only safe, non-entity info.
 */
public record AuthenticatedEmployee(Long id, String email) implements Serializable {}
