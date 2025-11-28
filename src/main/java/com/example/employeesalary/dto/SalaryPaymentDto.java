package com.example.employeesalary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO representing a salary payment sent to the frontend.
 *
 * Layer: DTO (Entity -> Repository -> Service -> Controller -> DTO)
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
