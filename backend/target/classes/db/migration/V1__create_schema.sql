CREATE TABLE IF NOT EXISTS courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    instructor VARCHAR(120) NOT NULL,
    total_students INT NOT NULL,
    completion_rate DOUBLE NOT NULL,
    dropout_rate DOUBLE NOT NULL,
    average_grade DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    course_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    progress INT NOT NULL,
    grade DOUBLE NOT NULL,
    attendance DOUBLE NOT NULL,
    engagement_score INT NOT NULL,
    last_login DATETIME NOT NULL,
    avatar VARCHAR(255),
    CONSTRAINT fk_students_course FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    enrollment_date DATE NOT NULL,
    progress INT NOT NULL,
    final_grade DOUBLE NOT NULL,
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_enrollments_course FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE IF NOT EXISTS analytics_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    event_type VARCHAR(80) NOT NULL,
    description VARCHAR(300) NOT NULL,
    event_date DATETIME NOT NULL,
    CONSTRAINT fk_events_student FOREIGN KEY (student_id) REFERENCES students(id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    revoked BOOLEAN NOT NULL,
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_students_status ON students(status);
CREATE INDEX idx_students_course ON students(course_id);
CREATE INDEX idx_events_date ON analytics_events(event_date);
