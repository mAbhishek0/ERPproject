package com.example.employeesalary.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO representing a single salary payment row to be shown
 * in the salary history table on the frontend.
 */
public class SalaryPaymentDto {

    private Long id;
    private int payYear;
    private int payMonth;
    private LocalDate paymentDate;
    private BigDecimal grossAmount;
    private BigDecimal totalDeductions;
    private BigDecimal netAmount;
    private String remarks;

    public SalaryPaymentDto() {
    }

    public SalaryPaymentDto(Long id,
                            int payYear,
                            int payMonth,
                            LocalDate paymentDate,
                            BigDecimal grossAmount,
                            BigDecimal totalDeductions,
                            BigDecimal netAmount,
                            String remarks) {
        this.id = id;
        this.payYear = payYear;
        this.payMonth = payMonth;
        this.paymentDate = paymentDate;
        this.grossAmount = grossAmount;
        this.totalDeductions = totalDeductions;
        this.netAmount = netAmount;
        this.remarks = remarks;
    }

    // ---- Getters and setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getPayYear() {
        return payYear;
    }

    public void setPayYear(int payYear) {
        this.payYear = payYear;
    }

    public int getPayMonth() {
        return payMonth;
    }

    public void setPayMonth(int payMonth) {
        this.payMonth = payMonth;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public void setGrossAmount(BigDecimal grossAmount) {
        this.grossAmount = grossAmount;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public void setTotalDeductions(BigDecimal totalDeductions) {
        this.totalDeductions = totalDeductions;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
