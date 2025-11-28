package com.example.employeesalary.api.dto;

/**
 * DTO used for login requests.
 *
 * The React frontend will send JSON like:
 * {
 *   "email": "user@example.com",
 *   "password": "secret"
 * }
 */
public class LoginRequestDto {

    private String email;
    private String password;

    public LoginRequestDto() {
    }

    public LoginRequestDto(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // ---- Getters and setters ----

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
