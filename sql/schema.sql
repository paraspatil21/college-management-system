DROP DATABASE IF EXISTS College_database;
CREATE DATABASE College_database;
USE College_database;

-- Users table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Faculty', 'Student', 'HOD') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    contact VARCHAR(15),
    email VARCHAR(100)
);

-- Departments table
CREATE TABLE departments (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) UNIQUE NOT NULL,
    hod_id INT,
    FOREIGN KEY (hod_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Students table
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    dept_id INT,
    roll_number VARCHAR(20) UNIQUE,
    current_semester INT DEFAULT 1,
    fee_status ENUM('Paid', 'Pending', 'Partial') DEFAULT 'Pending',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id) ON DELETE SET NULL
);

-- Admission Requests
CREATE TABLE admission_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    contact VARCHAR(15),
    course_interested VARCHAR(50),
    status ENUM('Pending', 'Approved', 'Rejected') DEFAULT 'Pending'
);

-- Fee Tracking
CREATE TABLE fees (
    fee_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    total_fee DECIMAL(10,2),
    paid_fee DECIMAL(10,2) DEFAULT 0.00,
    due_date DATE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Simplified Hostel Management
CREATE TABLE hostel (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(20),
    student_name VARCHAR(100),
    room_number VARCHAR(20),
    fees DECIMAL(10,2),
    start_date DATE,
    end_date DATE
);

-- Simplified Library Management
CREATE TABLE library (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(20),
    student_name VARCHAR(100),
    book_number VARCHAR(50),
    fees DECIMAL(10,2),
    start_date DATE,
    end_date DATE
);

-- Insert Default Admin
INSERT INTO users (username, password, role, full_name) 
VALUES ('surya_ind_admin', 'surya@1234', 'Admin', 'Admin Head');
