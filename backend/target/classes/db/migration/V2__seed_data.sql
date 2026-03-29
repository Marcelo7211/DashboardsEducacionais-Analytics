CREATE TEMPORARY TABLE seq (
    n INT PRIMARY KEY
);

INSERT INTO seq (n) VALUES
(1), (2), (3), (4), (5),
(6), (7), (8), (9), (10),
(11), (12), (13), (14), (15),
(16), (17), (18), (19), (20);

INSERT INTO courses (name, instructor, total_students, completion_rate, dropout_rate, average_grade)
SELECT
    CONCAT('Curso ', n),
    CONCAT('Instrutor ', n),
    30 + n,
    70 + (n % 20),
    5 + (n % 10),
    6 + ((n % 40) / 10.0)
FROM seq;

INSERT INTO users (name, email, password, role, active, created_at)
SELECT
    CONCAT('Usuário ', n),
    CONCAT('user', n, '@edtech.local'),
    '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5Q7M7U8J0uIK4WMbe6PfUu8tk4e6.',
    CASE WHEN n % 3 = 0 THEN 'ADMIN' WHEN n % 3 = 1 THEN 'MANAGER' ELSE 'ANALYST' END,
    true,
    DATE_SUB(NOW(), INTERVAL n DAY)
FROM seq;

INSERT INTO students (name, email, course_id, status, progress, grade, attendance, engagement_score, last_login, avatar)
SELECT
    CONCAT('Aluno ', n),
    CONCAT('aluno', n, '@mail.com'),
    n,
    CASE WHEN n % 3 = 0 THEN 'FORMADO' WHEN n % 3 = 1 THEN 'ATIVO' ELSE 'EVADIDO' END,
    40 + (n % 60),
    5 + ((n % 50) / 10.0),
    60 + (n % 41),
    45 + (n % 56),
    DATE_SUB(NOW(), INTERVAL n HOUR),
    CONCAT('https://i.pravatar.cc/150?img=', n)
FROM seq;

INSERT INTO enrollments (student_id, course_id, enrollment_date, progress, final_grade)
SELECT
    n,
    n,
    DATE_SUB(CURDATE(), INTERVAL (30 + n) DAY),
    35 + (n % 65),
    5 + ((n % 50) / 10.0)
FROM seq;

INSERT INTO analytics_events (student_id, event_type, description, event_date)
SELECT
    n,
    CASE WHEN n % 2 = 0 THEN 'LOGIN' ELSE 'AULA_CONCLUIDA' END,
    CONCAT('Evento gerado automaticamente para aluno ', n),
    DATE_SUB(NOW(), INTERVAL n DAY)
FROM seq;

INSERT INTO refresh_tokens (user_id, token, expires_at, revoked)
SELECT
    n,
    CONCAT('seed-refresh-token-', n),
    DATE_ADD(NOW(), INTERVAL 7 DAY),
    CASE WHEN n % 5 = 0 THEN true ELSE false END
FROM seq;

DROP TEMPORARY TABLE seq;
