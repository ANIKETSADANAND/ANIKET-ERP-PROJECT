USE erp_main;

-- Drop in reverse dependency order
DROP TABLE IF EXISTS grades;
DROP TABLE IF EXISTS grade_components;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS sections;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS instructors;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS settings;

CREATE TABLE students (
    user_id INT PRIMARY KEY,
    roll_no VARCHAR(32),
    program VARCHAR(64),
    year INT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE instructors (
    user_id INT PRIMARY KEY,
    department VARCHAR(64),
    designation VARCHAR(64) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(16) UNIQUE NOT NULL,
    title VARCHAR(128) NOT NULL,
    credits INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sections (
    section_id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    instructor_id INT NULL,
    day_time VARCHAR(64),
    room VARCHAR(32),
    capacity INT NOT NULL,
    semester VARCHAR(16),
    year INT,
    FOREIGN KEY (course_id) REFERENCES courses(course_id),
    FOREIGN KEY (instructor_id) REFERENCES instructors(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE enrollments (
    enrollment_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    section_id INT NOT NULL,
    status ENUM('ENROLLED','DROPPED','COMPLETED') DEFAULT 'ENROLLED',
    UNIQUE KEY uniq_enroll (student_id, section_id),
    FOREIGN KEY (student_id) REFERENCES students(user_id),
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE grade_components (
    gc_id INT AUTO_INCREMENT PRIMARY KEY,
    section_id INT NOT NULL,
    name VARCHAR(64) NOT NULL,
    weight DECIMAL(5,2) NOT NULL,
    FOREIGN KEY (section_id) REFERENCES sections(section_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    gc_id INT NOT NULL,
    score DECIMAL(7,2),
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id),
    FOREIGN KEY (gc_id) REFERENCES grade_components(gc_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Settings (for maintenance mode)
CREATE TABLE settings (
    `key` VARCHAR(64) PRIMARY KEY,
    `value` VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample profiles
INSERT INTO students (user_id, roll_no, program, year) VALUES
(3, '2028CS001', 'BTech CSE', 2),
(4, '2028CS002', 'BTech CSE', 2);

INSERT INTO instructors (user_id, department, designation) VALUES
(2, 'CSE', 'Assistant Professor');

-- Demo courses
INSERT INTO courses (code, title, credits) VALUES
('CS101', 'Introduction to Programming', 4),
('CS201', 'Data Structures', 4);

-- Demo sections
INSERT INTO sections (course_id, instructor_id, day_time, room, capacity, semester, year) VALUES
(1, 2, 'Mon/Wed 09:00-10:30', 'R101', 40, 'Fall', 2025),
(2, 2, 'Tue/Thu 11:00-12:30', 'R102', 30, 'Fall', 2025);

-- Demo enrollment (stu1 in section 1)
INSERT INTO enrollments (student_id, section_id, status) VALUES
(3, 1, 'ENROLLED');

-- Maintenance OFF
INSERT INTO settings (`key`, `value`) VALUES ('maintenance_on','false');
