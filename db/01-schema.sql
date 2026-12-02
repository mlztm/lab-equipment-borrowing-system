-- 实验五：校园实验室设备借用系统 建表脚本
-- JavaEE8 + Tomcat9 + MySQL8.0，字符集统一 utf8mb4
CREATE DATABASE IF NOT EXISTS lab7_equipment
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE lab7_equipment;

DROP TABLE IF EXISTS tb_operation_log;
DROP TABLE IF EXISTS tb_borrow_request;
DROP TABLE IF EXISTS tb_equipment;
DROP TABLE IF EXISTS tb_user;

CREATE TABLE tb_user (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    username     VARCHAR(30) NOT NULL COMMENT '登录名',
    password_hash CHAR(64)   NOT NULL COMMENT 'SHA-256 十六进制摘要',
    display_name VARCHAR(30) NOT NULL COMMENT '姓名',
    role         VARCHAR(10) NOT NULL COMMENT 'ADMIN/TEACHER/STUDENT',
    student_no   VARCHAR(20) DEFAULT NULL COMMENT '学号，教职工为空',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

CREATE TABLE tb_equipment (
    id                 BIGINT      NOT NULL AUTO_INCREMENT,
    name               VARCHAR(60) NOT NULL COMMENT '设备名称',
    category           VARCHAR(30) NOT NULL COMMENT '类别',
    lab_room           VARCHAR(30) NOT NULL COMMENT '存放实验室',
    total_quantity     INT         NOT NULL COMMENT '总库存',
    available_quantity INT         NOT NULL COMMENT '当前可借数量',
    status             VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                       COMMENT 'AVAILABLE/LOW_STOCK/OUT_OF_STOCK/UNDER_REPAIR',
    version            INT         NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    create_time        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_equipment_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账';

CREATE TABLE tb_borrow_request (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    equipment_id         BIGINT       NOT NULL,
    equipment_name       VARCHAR(60)  NOT NULL COMMENT '冗余设备名，便于历史追溯',
    applicant_id         BIGINT       NOT NULL COMMENT '申请人用户ID',
    applicant            VARCHAR(30)  NOT NULL,
    student_no           VARCHAR(20)  NOT NULL,
    quantity             INT          NOT NULL,
    reason               VARCHAR(300) NOT NULL,
    expected_borrow_date DATE         NOT NULL,
    expected_return_date DATE         NOT NULL,
    status               VARCHAR(20)  NOT NULL
                         COMMENT 'PENDING/APPROVED/REJECTED/BORROWED/RETURNED',
    approver             VARCHAR(30)  DEFAULT NULL,
    approval_comment     VARCHAR(300) DEFAULT NULL,
    applied_at           DATETIME     NOT NULL,
    approved_at          DATETIME     DEFAULT NULL,
    returned_at          DATETIME     DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_borrow_status (status),
    KEY idx_borrow_equipment (equipment_id),
    CONSTRAINT fk_borrow_equipment FOREIGN KEY (equipment_id)
        REFERENCES tb_equipment (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借用申请';

CREATE TABLE tb_operation_log (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    action      VARCHAR(30) NOT NULL COMMENT '动作名称',
    operator    VARCHAR(30) NOT NULL COMMENT '操作人显示名',
    target_type VARCHAR(30) NOT NULL,
    target_id   BIGINT      DEFAULT NULL,
    detail      VARCHAR(300) NOT NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_log_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';
