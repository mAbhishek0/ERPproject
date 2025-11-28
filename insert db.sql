-- data.sql
USE employee_salary_db;

-- 1. Insert Departments
INSERT INTO departments (department_id, name, description) VALUES
(1, 'Engineering', 'Software Development Team'),
(2, 'Engineering', 'Responsible for software development, system architecture, and maintenance.'),
(3, 'Human Resources', 'Handles recruitment, employee relations, and payroll administration.'),
(4, 'Finance', 'Manages company finances, budgeting, and financial reporting.'),
(5, 'Sales', 'Focuses on customer acquisition, revenue growth, and client relationships.'),
(6, 'Marketing', 'Oversees branding, advertising campaigns, and market research.'),
(7, 'IT Support', 'Provides technical assistance and manages internal hardware/software.');

-- 2. Insert Employees
-- Note: IDs are explicit to match your output (1, 2, 3, 6)
INSERT INTO employees (employee_id, first_name, last_name, employee_code, email, title, photograph_path, department_id, password_hash, join_date, is_active, current_monthly_salary) VALUES
(1, 'Test', 'User', 'EMP001', 'employee1@example.com', NULL, 'profile_images/image.png', 2, '$2a$10$X8bZDvbSvDmWHO/YhQw77.vYXROs.vrDk1tbTLOnOPmGH5y491b2G', '2024-01-01', 1, 60000.00),
(2, 'John', 'Doe', 'E12345', 'employee2@example.com', NULL, 'profile_images/image.png', 1, '$2a$10$X8bZDvbSvDmWHO/YhQw77.vYXROs.vrDk1tbTLOnOPmGH5y491b2G', '2024-01-15', 1, 50000.00),
(3, 'A', 'M', 'EMP-GOOGLE-01', 'am6156322@gmail.com', NULL, 'profile_images/image.png', 4, '$2a$10$X8bZDvbSvDmWHO/YhQw77.vYXROs.vrDk1tbTLOnOPmGH5y491b2G', '2025-11-23', 1, 7500.00),
(6, 'abhishek', NULL, 'EMP-820499DF', 'employee2077@gmail.com', NULL, 'profile_images/image.png', NULL, NULL, '2025-11-26', 1, 0.00);

-- 3. Insert Salaries
INSERT INTO employee_salary (id, employee_id, pay_year, pay_month, payment_date, gross_amount, total_deductions, net_amount, remarks) VALUES
(1, 1, 2025, 1, '2025-01-31', 60000.00, 5000.00, 55000.00, 'January salary'),
(2, 1, 2025, 2, '2025-02-28', 60000.00, 5200.00, 54800.00, 'February salary'),
(3, 1, 2025, 3, '2025-03-31', 62000.00, 5300.00, 56700.00, 'March salary with bonus');