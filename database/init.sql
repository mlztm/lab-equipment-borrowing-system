CREATE DATABASE IF NOT EXISTS lab2_javaee8
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE lab2_javaee8;

CREATE TABLE IF NOT EXISTS lab_borrow_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    equipment_name VARCHAR(60) NOT NULL,
    borrower_name VARCHAR(30) NOT NULL,
    borrow_purpose VARCHAR(120) NOT NULL,
    expected_borrow_time DATETIME NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO lab_borrow_record
    (equipment_name, borrower_name, borrow_purpose, expected_borrow_time)
VALUES
    ('网络分析仪', '陈自维', '计算机网络课程实验数据采集', '2026-12-03 14:00:00'),
    ('树莓派实验套件', '陈自维', '嵌入式课程综合实践', '2026-12-05 09:30:00'),
    ('数字示波器', '陈自维', 'JavaEE8实验课程波形测量', '2026-12-08 10:00:00');
