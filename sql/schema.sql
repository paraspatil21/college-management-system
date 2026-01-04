DROP DATABASE IF EXISTS College_database;
CREATE DATABASE College_database;
USE College_database;

-- ==========================================
-- MODULE 1: USER & STAKEHOLDER MANAGEMENT
-- ==========================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('Admin', 'Faculty', 'Student', 'HOD') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    contact VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Internal Departments (Source of truth for academic division)
CREATE TABLE departments (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) UNIQUE NOT NULL
);

-- ==========================================
-- MODULE 2: STUDENT ADMISSION MANAGEMENT
-- ==========================================
CREATE TABLE admission_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    contact VARCHAR(15),
    course_applying VARCHAR(50) NOT NULL,
    documents_verified BOOLEAN DEFAULT FALSE,
    status ENUM('Pending', 'Approved', 'Rejected') DEFAULT 'Pending',
    application_date DATE NOT NULL,
    CONSTRAINT chk_status_verification CHECK (status <> 'Approved' OR documents_verified = TRUE)
);

-- ==========================================
-- MODULE 3: STUDENT PERSONAL PROFILE MANAGEMENT
-- ==========================================
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    roll_number VARCHAR(20) UNIQUE NOT NULL,
    dept_id INT,
    current_semester INT DEFAULT 1,
    address TEXT,
    blood_group VARCHAR(5),
    guardian_name VARCHAR(100),
    guardian_contact VARCHAR(15),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id) ON DELETE SET NULL,
    CONSTRAINT chk_sem CHECK (current_semester > 0 AND current_semester <= 8)
);

-- ==========================================
-- MODULE 6: FACULTY PROFILE MANAGEMENT
-- ==========================================
CREATE TABLE faculty (
    faculty_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    dept_id INT,
    specialization VARCHAR(100),
    qualification VARCHAR(100),
    joining_date DATE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id) ON DELETE SET NULL
);

-- ==========================================
-- MODULE 8: COURSE & SUBJECT MANAGEMENT
-- ==========================================
CREATE TABLE courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) UNIQUE NOT NULL,
    duration_years INT NOT NULL CHECK (duration_years > 0)
);

CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20) UNIQUE NOT NULL,
    subject_name VARCHAR(100) NOT NULL,
    course_id INT,
    semester INT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE
);

-- ==========================================
-- MODULE 4: STUDENT ACADEMIC RECORDS MANAGEMENT
-- ==========================================
CREATE TABLE academic_records (
    record_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    marks_obtained DECIMAL(5,2) DEFAULT 0.00,
    total_marks DECIMAL(5,2) DEFAULT 100.00,
    grade VARCHAR(2),
    semester INT,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE,
    CONSTRAINT chk_marks CHECK (marks_obtained <= total_marks AND marks_obtained >= 0)
);

-- ==========================================
-- MODULE 5: ATTENDANCE MANAGEMENT SYSTEM
-- ==========================================
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('Present', 'Absent', 'Late') DEFAULT 'Present',
    marked_by INT, -- Faculty User ID
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(subject_id) ON DELETE CASCADE,
    FOREIGN KEY (marked_by) REFERENCES users(id) ON DELETE SET NULL
);

-- ==========================================
-- MODULE 9: LIBRARY MANAGEMENT SYSTEM
-- ==========================================
CREATE TABLE books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    book_number VARCHAR(50) UNIQUE NOT NULL,
    available_qty INT DEFAULT 1 CHECK (available_qty >= 0)
);

CREATE TABLE library_transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    book_id INT NOT NULL,
    issue_date DATE NOT NULL,
    return_date DATE,
    actual_return_date DATE,
    late_fee DECIMAL(10,2) DEFAULT 0.00,
    status ENUM('Issued', 'Returned', 'Lost') DEFAULT 'Issued',
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE
);

-- ==========================================
-- MODULE 10 & 11: FEE STRUCTURE & PAYMENT
-- ==========================================
CREATE TABLE fee_structures (
    structure_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    semester INT NOT NULL,
    total_fee DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE,
    UNIQUE(course_id, semester)
);

CREATE TABLE fee_payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    semester INT NOT NULL,
    paid_amount DECIMAL(10,2) DEFAULT 0.00,
    payment_status ENUM('Unpaid', 'Partial', 'Paid') DEFAULT 'Unpaid',
    last_payment_date DATE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- ==========================================
-- MODULE 12: HOSTEL MANAGEMENT SYSTEM
-- ==========================================
CREATE TABLE hostel_rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(20) UNIQUE NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),
    occupancy INT DEFAULT 0 CHECK (occupancy <= capacity),
    room_type ENUM('AC', 'Non-AC'),
    base_fee DECIMAL(10,2) NOT NULL
);

CREATE TABLE hostel_allocations (
    allocation_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    room_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status ENUM('Active', 'Vacated') DEFAULT 'Active',
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES hostel_rooms(room_id) ON DELETE CASCADE
);

-- ==========================================
-- INITIAL DATA FOR INTEGRATION DEMO
-- ==========================================
INSERT INTO departments (dept_name) VALUES ('Computer Science'), ('Electrical'), ('Mechanical');
INSERT INTO courses (course_name, duration_years) VALUES ('B.Tech CSE', 4), ('B.Tech ME', 4);
INSERT INTO subjects (subject_code, subject_name, course_id, semester) VALUES ('CS101', 'Intro to Java', 1, 1), ('ME101', 'Thermodynamics', 2, 1);
INSERT INTO books (title, author, book_number, available_qty) VALUES ('Clean Code', 'Robert Martin', 'BK001', 5);
INSERT INTO hostel_rooms (room_number, capacity, room_type, base_fee) VALUES ('101', 2, 'AC', 50000.00);

-- Default Super Admin
INSERT INTO users (username, password, role, full_name) VALUES ('surya_ind_admin', 'surya@1234', 'Admin', 'Chief Administrator');
