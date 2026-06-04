 -- DROP DATABASE IF EXISTS absents_db;
CREATE DATABASE IF NOT EXISTS absents_db;
USE absents_db;

-- Drop tables in correct order to avoid foreign key constraint errors
DROP TABLE IF EXISTS marks;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS announcements;
DROP TABLE IF EXISTS subjects;
DROP TABLE IF EXISTS faculty;
DROP TABLE IF EXISTS branches;
DROP TABLE IF EXISTS users;

-- 1. Users Table (Matches UserDAO)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL, -- Storing plain text as per current UserDAO, consider hashing later
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'FACULTY', 'STUDENT')),
    email VARCHAR(100),
    phone VARCHAR(20)
);

-- 2. Branches Table (Matches BranchDAO)
CREATE TABLE branches (
    branch_id INT AUTO_INCREMENT PRIMARY KEY,
    branch_name VARCHAR(100) NOT NULL UNIQUE
);

-- 3. Faculty Table (Matches FacultyDAO)
CREATE TABLE faculty (
    faculty_id INT AUTO_INCREMENT PRIMARY KEY,
    faculty_name VARCHAR(100) NOT NULL UNIQUE
);

-- 4. Subjects Table (Matches SubjectDAO)
CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(100) NOT NULL UNIQUE
);

-- 5. Students Table (Matches StudentDAO)
CREATE TABLE students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    student_name VARCHAR(100) NOT NULL,
    roll_no VARCHAR(50) NOT NULL UNIQUE,
    branch_id INT,
    year INT,
    section VARCHAR(10),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (branch_id) REFERENCES branches(branch_id) ON DELETE CASCADE
);

-- 6. Attendance Table (Matches AttendanceDAO)
-- Note: AttendanceDAO uses 'roll_no' column name in its INSERT statement
CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(50), 
    subject VARCHAR(100),
    date DATE,
    status VARCHAR(20),
    UNIQUE KEY unique_attendance (roll_no, subject, date),
    FOREIGN KEY (roll_no) REFERENCES students(roll_no) ON DELETE CASCADE
);

-- 7. Marks Table (Matches MarksDAO)
-- Note: MarksDAO uses 'student_roll' column name in its INSERT statement
CREATE TABLE marks (
    mark_id INT AUTO_INCREMENT PRIMARY KEY,
    student_roll VARCHAR(50),
    subject VARCHAR(100),
    exam_type VARCHAR(50),
    marks_obtained DECIMAL(5,2),
    max_marks DECIMAL(5,2),
    remarks VARCHAR(255),
    UNIQUE KEY unique_mark (student_roll, subject, exam_type),
    FOREIGN KEY (student_roll) REFERENCES students(roll_no) ON DELETE CASCADE
);

-- 8. Announcements Table (Matches AnnouncementDAO)
CREATE TABLE announcements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255),
    message TEXT,
    date_posted DATE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================
-- SEED DATA (Initial Data for Testing)
-- ==========================================

-- 1. Insert Users
INSERT INTO users (username, password, role, email) VALUES 
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', 'admin@sas.com'),
('faculty1', '7097a6e977067727177e9871554303841195997970e749a3e98f200d86475d45', 'FACULTY', 'faculty1@sas.com'),
('student1', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'student1@sas.com');

-- 2. Insert Branches
INSERT INTO branches (branch_name) VALUES 
('Computer Science & Engineering'),
('AI & Data Science'),
('Cyber Security'),
('Electronics & Communication'),
('Information Technology'),
('Robotics & Automation');

-- 3. Insert Subjects
INSERT INTO subjects (subject_name) VALUES 
('Artificial Intelligence'),
('Machine Learning'),
('Data Science'),
('Cloud Computing'),
('Cyber Security'),
('Internet of Things'),
('Blockchain Technology'),
('DevOps'),
('Generative AI'),
('Quantum Computing'),
('Full Stack Development');

-- 4. Insert Faculty
INSERT INTO faculty (faculty_name) VALUES 
('Dr. Smith'),
('Prof. Johnson');

-- 5. Insert Student Profile (Linking 'student1' user to a Student profile)
INSERT INTO students (user_id, student_name, roll_no, branch_id, year, section) 
VALUES (
    (SELECT user_id FROM users WHERE username='student1'), 
    'John Doe', 
    'S101', 
    (SELECT branch_id FROM branches WHERE branch_name='Computer Science & Engineering'), 
    2024, 
    'A'
);

-- 6. Insert Sample Announcement
INSERT INTO announcements (title, message, date_posted) VALUES 
('Welcome to SAS', 'The Student Attendance System is now live.', CURDATE());

-- ==========================================
-- ADD 30 RANDOM INDIAN STUDENTS
-- Password for all is 'pass123'
-- ==========================================

INSERT INTO users (username, password, role, email) VALUES 
('aarav', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'aarav@sas.com'),
('vivaan', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'vivaan@sas.com'),
('aditya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'aditya@sas.com'),
('vihaan', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'vihaan@sas.com'),
('arjun', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'arjun@sas.com'),
('sai', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'sai@sas.com'),
('reyansh', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'reyansh@sas.com'),
('ayaan', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'ayaan@sas.com'),
('krishna', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'krishna@sas.com'),
('ishaan', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'ishaan@sas.com'),
('shaurya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'shaurya@sas.com'),
('atharv', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'atharv@sas.com'),
('arnav', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'arnav@sas.com'),
('kabir', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'kabir@sas.com'),
('anika', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'anika@sas.com'),
('diya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'diya@sas.com'),
('saanvi', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'saanvi@sas.com'),
('aadhya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'aadhya@sas.com'),
('myra', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'myra@sas.com'),
('pari', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'pari@sas.com'),
('anaya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'anaya@sas.com'),
('prisha', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'prisha@sas.com'),
('riya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'riya@sas.com'),
('kyra', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'kyra@sas.com'),
('shanaya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'shanaya@sas.com'),
('amara', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'amara@sas.com'),
('meera', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'meera@sas.com'),
('aarya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'aarya@sas.com'),
('avni', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'avni@sas.com'),
('nitya', '9b71d224bd62f3785d96d46ad3ea3d73319bfbc2890caadae2dff72519673ca7', 'STUDENT', 'nitya@sas.com');

INSERT INTO students (user_id, student_name, roll_no, branch_id, year, section) VALUES 
((SELECT user_id FROM users WHERE username='aarav'), 'Aarav Patel', 'S201', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='vivaan'), 'Vivaan Rao', 'S202', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='aditya'), 'Aditya Sharma', 'S203', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='vihaan'), 'Vihaan Singh', 'S204', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='arjun'), 'Arjun Kumar', 'S205', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='sai'), 'Sai Gupta', 'S206', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='reyansh'), 'Reyansh Verma', 'S207', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='ayaan'), 'Ayaan Mehta', 'S208', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='krishna'), 'Krishna Reddy', 'S209', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='ishaan'), 'Ishaan Malhotra', 'S210', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='shaurya'), 'Shaurya Joshi', 'S211', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='atharv'), 'Atharv Desai', 'S212', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='arnav'), 'Arnav Jain', 'S213', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='kabir'), 'Kabir Roy', 'S214', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='anika'), 'Anika Kaur', 'S215', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='diya'), 'Diya Choudhury', 'S216', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='saanvi'), 'Saanvi Agarwal', 'S217', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='aadhya'), 'Aadhya Nair', 'S218', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='myra'), 'Myra Kapoor', 'S219', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='pari'), 'Pari Saxena', 'S220', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='anaya'), 'Anaya Bhat', 'S221', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='prisha'), 'Prisha Banerjee', 'S222', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='riya'), 'Riya Ghosh', 'S223', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='kyra'), 'Kyra Das', 'S224', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='shanaya'), 'Shanaya Chatterjee', 'S225', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='amara'), 'Amara Bose', 'S226', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='meera'), 'Meera Iyer', 'S227', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='aarya'), 'Aarya Pillai', 'S228', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='avni'), 'Avni Nanda', 'S229', 1, 2024, 'A'),
((SELECT user_id FROM users WHERE username='nitya'), 'Nitya Kulkarni', 'S230', 1, 2024, 'A');
