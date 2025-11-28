package com.example.employeesalary.api.dto;

public class GoogleLoginRequestDto {
    private String token; // The ID Token from Google

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}