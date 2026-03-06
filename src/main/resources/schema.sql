CREATE DATABASE IF NOT EXISTS labsphere;
USE labsphere;

CREATE TABLE patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    age INT,
    gender VARCHAR(20),
    phone VARCHAR(50),
    email VARCHAR(100)
);

CREATE TABLE tests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    test_name VARCHAR(255) NOT NULL,
    test_code VARCHAR(50) UNIQUE NOT NULL,
    category VARCHAR(100) DEFAULT 'General Pathology',
    unit VARCHAR(50),
    min_range DECIMAL(10, 4),
    max_range DECIMAL(10, 4),
    description TEXT,
    price DECIMAL(10, 2) DEFAULT 0.00,
    image_url VARCHAR(500)
);

CREATE TABLE samples (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    test_id INT NOT NULL,
    status VARCHAR(50) NOT NULL, -- 'Collected', 'In Progress', 'Completed'
    collected_date DATETIME NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE
);

CREATE TABLE results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sample_id INT NOT NULL UNIQUE,
    result_value DECIMAL(10, 4) NOT NULL,
    abnormal_flag BOOLEAN DEFAULT FALSE,
    result_date DATETIME NOT NULL,
    FOREIGN KEY (sample_id) REFERENCES samples(id) ON DELETE CASCADE
);

CREATE TABLE health_packages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    package_name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00
);

CREATE TABLE package_tests (
    package_id INT NOT NULL,
    test_id INT NOT NULL,
    PRIMARY KEY (package_id, test_id),
    FOREIGN KEY (package_id) REFERENCES health_packages(id) ON DELETE CASCADE,
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE
);

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    patient_id INT,
    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE SET NULL
);

-- Insert default admin (password is 'admin' hashed with SHA-256 for simplicity in this mockup)
INSERT INTO users (username, password_hash, role) VALUES ('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN');
