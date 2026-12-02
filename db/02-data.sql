-- 实验五：测试数据（密码均为 SHA-256 摘要）
USE lab7_equipment;

INSERT INTO tb_user (username, password_hash, display_name, role, student_no) VALUES
('admin',   '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '系统管理员', 'ADMIN',   NULL),
('teacher', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '王建国',     'TEACHER', NULL),
('student', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '陈自维',     'STUDENT', '24110741102'),
('liucy',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '刘春雨',     'STUDENT', NULL);

INSERT INTO tb_equipment (name, category, lab_room, total_quantity, available_quantity, status) VALUES
('数字示波器',     '电子测量', 'A302', 4, 4, 'AVAILABLE'),
('STM32 开发板',   '嵌入式',   'A305', 10, 7, 'AVAILABLE'),
('3D 打印机',      '机械加工', 'B101', 2, 0, 'OUT_OF_STOCK'),
('高速离心机',     '生物实验', 'C204', 1, 0, 'UNDER_REPAIR'),
('激光测距仪',     '电子测量', 'A302', 3, 1, 'LOW_STOCK'),
('可编程直流电源', '电子测量', 'A302', 5, 5, 'AVAILABLE');
