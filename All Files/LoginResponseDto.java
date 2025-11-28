package com.example.employeesalary.api.dto;

/**
 * DTO returned by the login endpoint.
 *
 * Contains a JWT token and the basic employee profile information
 * that the frontend can store in its state.
 */
public class LoginResponseDto {

    private String token;
    private EmployeeProfileDto profile;

    public LoginResponseDto() {
    }

    public LoginResponseDto(String token, EmployeeProfileDto profile) {
        this.token = token;
        this.profile = profile;
    }

    // ---- Getters and setters ----

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public EmployeeProfileDto getProfile() {
        return profile;
    }

    public void setProfile(EmployeeProfileDto profile) {
        this.profile = profile;
    }
}
