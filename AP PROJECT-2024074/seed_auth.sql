USE erp_auth;

DROP TABLE IF EXISTS users_auth;

CREATE TABLE users_auth (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    role ENUM('ADMIN','INSTRUCTOR','STUDENT') NOT NULL,
    pwd_hash VARCHAR(255) NOT NULL,
    status ENUM('ACTIVE','DISABLED') DEFAULT 'ACTIVE',
    last_login TIMESTAMP NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- bcrypt hash for password "test123" you can regenerate later if needed

SET @p := '$2a$10$8bCq9Zq7xS3iQW5N2QHdBeqz4aEw9jKqj1yR6k2Qe0t0qN7cZ8zR6';

INSERT INTO users_auth (username, role, pwd_hash, status) VALUES
('admin1', 'ADMIN', @p, 'ACTIVE'),
('inst1', 'INSTRUCTOR', @p, 'ACTIVE'),
('stu1', 'STUDENT', @p, 'ACTIVE'),
('stu2', 'STUDENT', @p, 'ACTIVE');

CREATE INDEX idx_users_auth_username ON users_auth(username);
