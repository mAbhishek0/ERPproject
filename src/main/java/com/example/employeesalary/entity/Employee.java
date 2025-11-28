package com.example.employeesalary.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entity representing an employee in the system.
 *
 * Layer: Entity (Entity -> Repository -> Service -> Controller -> DTOs)
 */
@Entity
@Table(name = "employees", uniqueConstraints = {
        @UniqueConstraint(name = "uk_employee_code", columnNames = "employee_code"),
        @UniqueConstraint(name = "uk_employee_email", columnNames = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "passwordHash")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "employee_id")
    private Long id;

    @Column(name = "employee_code", length = 30, nullable = false)
    private String employeeCode;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(name = "email", length = 150, nullable = false)
    private String email;

    @Column(name = "title", length = 100)
    private String title;

    @Column(name = "photograph_path", length = 255)
    private String photographPath;

    @Column(name = "department_id")
    private Long departmentId;

    // OPTIONAL relation for convenience; read-only to keep departmentId as source
    // of truth
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    private Department department;

    /**
     * BCrypt hash of the employee's login password.
     */
    @Column(name = "password_hash", length = 200, nullable = true)
    private String passwordHash;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "current_monthly_salary", precision = 12, scale = 2, nullable = false)
    private BigDecimal currentMonthlySalary;

    // Convenience accessors for backward compatibility with existing code expecting
    // fullName
    public String getFullName() {
        String fn = firstName == null ? "" : firstName.trim();
        String ln = lastName == null ? "" : lastName.trim();
        return (fn + " " + ln).trim();
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            this.firstName = null;
            this.lastName = null;
            return;
        }
        String[] parts = fullName.trim().split("\\s+", 2);
        this.firstName = parts[0];
        this.lastName = parts.length > 1 ? parts[1] : "";
    }

}
