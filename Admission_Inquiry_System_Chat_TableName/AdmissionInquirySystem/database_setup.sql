CREATE DATABASE IF NOT EXISTS TiDB_Admission CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE TiDB_Admission;

CREATE TABLE IF NOT EXISTS admin (
  admin_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS students (
  student_id INT AUTO_INCREMENT PRIMARY KEY,
  student_name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  mobile VARCHAR(15) NOT NULL,
  password VARCHAR(100) NOT NULL,
  gender VARCHAR(20),
  qualification VARCHAR(100),
  address TEXT,
  account_status VARCHAR(20) NOT NULL DEFAULT 'Active',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS courses (
  course_id INT AUTO_INCREMENT PRIMARY KEY,
  course_name VARCHAR(100) NOT NULL,
  duration VARCHAR(50) NOT NULL,
  fees DECIMAL(12,2) NOT NULL DEFAULT 0,
  description TEXT,
  status VARCHAR(30) NOT NULL DEFAULT 'Active'
);

CREATE TABLE IF NOT EXISTS admissions (
  admission_id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  course_id INT NOT NULL,
  admission_date DATE NOT NULL,
  payment_status VARCHAR(30) NOT NULL DEFAULT 'Pending',
  admission_status VARCHAR(30) NOT NULL DEFAULT 'Pending',
  CONSTRAINT fk_admission_student FOREIGN KEY (student_id) REFERENCES students(student_id),
  CONSTRAINT fk_admission_course FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

CREATE TABLE IF NOT EXISTS inquiries (
  inquiry_id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  course_id INT NOT NULL,
  inquiry_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  message TEXT NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'Open',
  CONSTRAINT fk_inquiry_student FOREIGN KEY (student_id) REFERENCES students(student_id),
  CONSTRAINT fk_inquiry_course FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- Optional starter courses (only inserted when the table is empty)
INSERT INTO courses (course_name, duration, fees, description, status)
SELECT 'BCA', '3 Years', 45000, 'Bachelor of Computer Applications', 'Active'
WHERE NOT EXISTS (SELECT 1 FROM courses);
INSERT INTO courses (course_name, duration, fees, description, status)
SELECT 'BBA', '3 Years', 42000, 'Bachelor of Business Administration', 'Active'
WHERE (SELECT COUNT(*) FROM courses) = 1;

-- Admin <-> Student chat messages
CREATE TABLE IF NOT EXISTS chat (
  message_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  sender_role ENUM('ADMIN','STUDENT') NOT NULL,
  message_text VARCHAR(2000) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_read BOOLEAN NOT NULL DEFAULT FALSE,
  INDEX idx_chat_student_created (student_id, created_at),
  INDEX idx_chat_unread (sender_role, is_read),
  CONSTRAINT fk_chat_student FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);
