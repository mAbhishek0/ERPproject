-- schema.sql
CREATE DATABASE IF NOT EXISTS employee_salary_db;
USE employee_salary_db;

-- 1. Departments Table
CREATE TABLE IF NOT EXISTS departments (
    department_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (department_id)
);

-- 2. Employees Table
CREATE TABLE IF NOT EXISTS employees (
    employee_id BIGINT NOT NULL AUTO_INCREMENT,
    first_name VARCHAR(50) DEFAULT NULL,
    last_name VARCHAR(50) DEFAULT NULL,
    employee_code VARCHAR(30) NOT NULL,
    email VARCHAR(150) NOT NULL,
    title VARCHAR(100) DEFAULT NULL,
    photograph_path VARCHAR(255) DEFAULT NULL,
    department_id BIGINT DEFAULT NULL,
    password_hash VARCHAR(200) DEFAULT NULL,
    join_date DATE NOT NULL,
    is_active TINYINT(1) NOT NULL,
    current_monthly_salary DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (employee_id),
    UNIQUE KEY uq_employee_code (employee_code),
    UNIQUE KEY uq_email (email),
    KEY fk_department (department_id),
    CONSTRAINT fk_employee_department 
        FOREIGN KEY (department_id) 
        REFERENCES departments(department_id) 
        ON DELETE SET NULL
);

-- 3. Employee Salary Table
CREATE TABLE IF NOT EXISTS employee_salary (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_id BIGINT NOT NULL,
    pay_year INT NOT NULL,
    pay_month INT NOT NULL,
    payment_date DATE NOT NULL,
    gross_amount DECIMAL(12,2) NOT NULL,
    total_deductions DECIMAL(12,2) NOT NULL,
    net_amount DECIMAL(12,2) NOT NULL,
    remarks VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (id),
    KEY fk_employee_salary (employee_id),
    CONSTRAINT fk_salary_employee_id 
        FOREIGN KEY (employee_id) 
        REFERENCES employees(employee_id) 
        ON DELETE CASCADE
);